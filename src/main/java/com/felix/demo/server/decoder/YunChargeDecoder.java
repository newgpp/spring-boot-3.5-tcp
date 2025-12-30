package com.felix.demo.server.decoder;

import com.felix.demo.server.bean.NettyMessage;
import com.felix.demo.server.util.ByteBufReader;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.felix.demo.server.bean.NettyConstant.*;


/**
 * | 起始标志 | 数据长度 | 序列号域 | 加密标志 | 帧类型标志 | 消息体 | 帧校验域 |
 * | 1字节   | 1字节   | 2字节   | 1字节    | 1字节    | N字节  | 2字节   |
 * <p>
 * 起始标志: 固定0x68
 * 数据长度: 序列号域 + 加密标志 + 帧类型标志 + 消息体 （数据域长度不超过200）
 * 序列号域: 从0开始顺序增加, 如果是应答数据包, 则与询问数据包序号保持一致, 当桩与平台网络重连或溢出后归0
 * 加密标志: 只针对消息体（数据单元）。0x00:不加密，0x01:3DES
 * 帧类型标志: 定义了上下行数据帧
 */
public class YunChargeDecoder extends ByteToMessageDecoder {

    private static final Logger log = LoggerFactory.getLogger(YunChargeDecoder.class);

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {

        System.out.println("====> " + ByteBufUtil.hexDump(in));

        // 注意：此时 in 已经是 LengthFieldBasedFrameDecoder 切好的完整一帧！
        // 最小帧长：L = N + 8 = 0 + 8 = 8
        if (in.readableBytes() < 8) {
            log.warn("====>帧校验未通过-帧太短-丢弃本帧: {}", ByteBufUtil.hexDump(in));
            in.skipBytes(in.readableBytes());
            return;
        }
        // 直接读，不需要 mark/reset/find 帧头了！
        byte start = in.readByte();
        if (start != 0x68) {
            log.warn("====>帧校验未通过-帧头不是0x68-丢弃本帧");
            in.skipBytes(in.readableBytes());
            return;
        }

        // 数据域长度不超过200
        int dataLen = in.readUnsignedByte();
        if (dataLen < 0 || dataLen > 200) {
            log.warn("====>帧校验未通过-数据域长度非法: {}-丢弃本帧", dataLen);
            in.skipBytes(in.readableBytes());
            return;
        }

        // 已经读取2字节
        int i = in.readableBytes();
        if (i != dataLen + 2) { // 数据域 + 2字节校验
            log.warn("====>帧校验未通过-帧长度与数据域长度不匹配-预期数据域+校验{}字节，实际剩余{}-丢弃本帧", dataLen + 2, in.readableBytes());
            in.skipBytes(in.readableBytes());
            return;
        }

        NettyMessage msg = new NettyMessage();
        msg.setStartFlag((byte) 0x68);
        msg.setDataLength((short) dataLen);

        // 读取完整原始报文用于日志/校验
        in.resetReaderIndex();
        byte[] raw = new byte[in.readableBytes()];
        in.readBytes(raw);
        msg.setOriginalData(ByteBufUtil.hexDump(raw));

        // 重新定位到序列号开始
        in.readerIndex(2); // 跳过 0x68 + L

        msg.setPackageIndex((short) in.readUnsignedShort());
        msg.setEncryptionType(in.readByte());
        msg.setFrameType(in.readByte());

        Map<String, Object> dataMap = new HashMap<>(16);
        msg.setDataMap(dataMap);

        // 解析消息体（长度 = dataLen - 4）
        EYunChargeFrame eFrame = EYunChargeFrame.fromFrameType(FRAME_UP, msg.getFrameType());
        if (eFrame == null) {
            log.warn("====>帧校验未通过-帧类型未知:{}-丢弃本帧", msg.getFrameType());
            in.skipBytes(in.readableBytes());
            return;
        }

        switch (eFrame) {
            case UP_LOGIN -> parseUpLogin(in, dataMap);
            case UP_HEARTBEAT -> parseUpHeartbeat(in, dataMap);
            case UP_REALTIME_DATA -> parseUpRealtimeData(in, dataMap);
            default -> in.skipBytes(dataLen - 4);
        }

        // 读取校验（最后2字节）
        int checkSum = in.readUnsignedShort();

        out.add(msg); // 必须 add！Netty 才会继续调用 decode 处理下一个帧
    }

    private void parseUpLogin(ByteBuf buf, Map<String, Object> map) {
        map.put(KEY_DEVICE_NO, ByteBufReader.readHex(buf, 7));
        map.put("deviceType", ByteBufReader.readHex(buf, 1));
        map.put("gunCnt", buf.readUnsignedByte());
        map.put("edition", buf.readUnsignedByte());
        map.put("softEdition", ByteBufReader.readAscii(buf, 8));
        map.put("nicType", ByteBufReader.readHex(buf, 1));
        map.put("simInfo", ByteBufReader.readBCD(buf, 10));
        map.put("service", ByteBufReader.readHex(buf, 1));
    }

    private void parseUpHeartbeat(ByteBuf buf, Map<String, Object> map) {
        map.put(KEY_DEVICE_NO, ByteBufReader.readHex(buf, 7));
        map.put(KEY_GUN_NO, ByteBufReader.readBCD(buf, 1));
        map.put("gunStatus", ByteBufReader.readHex(buf, 1));
    }

    private void parseUpRealtimeData(ByteBuf buf, Map<String, Object> map) {
        map.put(KEY_TRANSACTION_NO, ByteBufReader.readHex(buf, 16));
        map.put(KEY_DEVICE_NO, ByteBufReader.readHex(buf, 7));
        map.put(KEY_GUN_NO, ByteBufReader.readBCD(buf, 1));
        map.put("gunStatus", ByteBufReader.readHex(buf, 1));
        map.put("gunHoming", ByteBufReader.readHex(buf, 1));
        map.put("gunInsert", ByteBufReader.readHex(buf, 1));
        map.put("outVoltage", buf.readUnsignedShort() * 0.1);
        map.put("outCurrent", buf.readUnsignedShort() * 0.1);
        map.put("temperature", buf.readUnsignedByte() - 50);
        buf.skipBytes(8);
        map.put("soc", buf.readUnsignedByte());
        map.put("maxTemperature", buf.readUnsignedByte() - 50);
        map.put("outTime", buf.readUnsignedShort());
        map.put("surTime", buf.readUnsignedShort());
        map.put("hasChargePower", buf.readUnsignedInt() * 0.0001);
        buf.skipBytes(4);
        map.put("totalFee", buf.readUnsignedInt() * 0.0001);
        map.put("codeError", buf.readUnsignedShort());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("Decoder 异常: {}", cause.getMessage());
        ctx.close();
    }
}


