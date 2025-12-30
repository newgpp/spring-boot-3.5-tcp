package com.felix.demo;

import com.felix.demo.server.util.ByteBufReader;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * | 起始标志 | 数据长度 | 序列号域 | 加密标志 | 帧类型标志 | 消息体 | 帧校验域 |
 * | 1字节   | 1字节   | 2字节   | 1字节    | 1字节    | N字节  | 2字节   |
 * <p>
 * 起始标志: 固定0x68
 * 数据长度: 序列号域 + 加密标志 + 帧类型标志 + 消息体
 * 序列号域: 从0开始顺序增加, 如果是应答数据包, 则与询问数据包序号保持一致, 当桩与平台网络重连或溢出后归0
 * 加密标志: 只针对消息体（数据单元）。0x00:不加密，0x01:3DES
 * 帧类型标志: 定义了上下行数据帧
 */
public class FrameByteBufTest {

    /**
     * 0x01
     */
    @Test
    public void hex_to_byteBuf_should_success() {
        //given
        String hexString = "6822010000012025102300000100021052312e372e322e3800000000000000000000000003cf";
        //when
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);
        try {
            String hexResult = ByteBufUtil.hexDump(buf);
            //then
            Assertions.assertThat(hexResult).isEqualTo(hexString);
        } finally {
            ReferenceCountUtil.release(buf);
        }
    }

    @Test
    public void check_bytes_should_success() {
        //given
        String hexString = "6822010000012025102300000100021052312e372e322e3800000000000000000000000003cf";
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);
        //when
        ByteBuf slice = buf.slice(1, 1);
        try {
            short i = slice.readUnsignedByte();
            int l = i + 4;
            //then
            int x = buf.readableBytes();
            Assertions.assertThat(l).isEqualTo(x);
        } finally {
            ReferenceCountUtil.release(buf);
            ReferenceCountUtil.release(slice);
        }
    }

    @Test
    public void decode_0x01_should_success() {
        //given
        String hexString = "6822010000012025102300000100021052312e372e322e3800000000000000000000000003cf";
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);
        //when
        ByteBuf slice = buf.slice(1, 1);
        int msgL = slice.readUnsignedByte() - 4;
        ByteBuf body = buf.slice(6, msgL);
        try {
            //then
            Map<String, Object> bodyMap = Map.of("桩编码", ByteBufReader.readBCD(body, 7)
                    , "桩类型", ByteBufReader.readHex(body, 1)
                    , "充电枪数量", ByteBufReader.readHex(body, 1)
                    , "通信协议版本", ByteBufReader.readHex(body, 1)
                    , "程序版本", ByteBufReader.readAscii(body, 8)
                    , "网络链接类型", ByteBufReader.readHex(body, 1)
                    , "Sim卡", ByteBufReader.readBCD(body, 10)
                    , "运营商", ByteBufReader.readHex(body, 1)
            );
            System.out.println(bodyMap);
        } finally {
            ReferenceCountUtil.release(buf);
            ReferenceCountUtil.release(slice);
            ReferenceCountUtil.release(body);
        }
    }

    /**
     * BMS 整车动力蓄电池系统额定容量=1350, BMS 整车动力蓄电池系统额定总电压=3328
     *
     * BMS 整车动力蓄电池系统额定容量=4605, BMS 整车动力蓄电池系统额定总电压=000d
     */
    @Test
    public void decode_0x15_should_success() {
        //given
//        String hexString = "684d33f70015102024121200010125111313142803361020241212000101050100034605000dffffffffffffffffffffffffffffffff4c43304345344343364e30303630313239ff00000000ffffffe7a1";
        String hexString = "684d56a40015102024121200010125102312374202621020241212000101050100067404950e4341544cffffffffffffffffffffffff4c57343333423132335031303438383834ffffffffffffffffbe40";
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);
        //when
        ByteBuf slice = buf.slice(1, 1);
        int msgL = slice.readUnsignedByte() - 4;
        ByteBuf body = buf.slice(6, msgL);
        try {
            //then
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("交易流水号", ByteBufReader.readBCD(body, 16));
            m.put("桩编号", ByteBufReader.readBCD(body, 7));
            m.put("枪号", ByteBufReader.readBCD(body, 1));
            m.put("BMS 通信协议版本号", ByteBufReader.readHex(body, 3));
            m.put("BMS 电池类型", ByteBufReader.readHex(body, 1));
            m.put("BMS 整车动力蓄电池系统额定容量", body.readShortLE());
            m.put("BMS 整车动力蓄电池系统额定总电压", body.readShortLE());
            m.put("BMS 电池生产厂商名称", ByteBufReader.readAscii(body, 4));
            m.put("BMS 电池组序号", ByteBufReader.readHex(body, 4));
            m.put("BMS 电池组生产日期年", ByteBufReader.readHex(body, 1));
            m.put("BMS 电池组生产日期月", ByteBufReader.readHex(body, 1));
            m.put("BMS 电池组生产日期日", ByteBufReader.readHex(body, 1));
            m.put("BMS 电池组充电次数", ByteBufReader.readHex(body, 3));
            m.put("BMS 电池组产权标识", ByteBufReader.readHex(body, 1));
            m.put("预留位", ByteBufReader.readHex(body, 1));
            m.put("BMS 车辆识别码", ByteBufReader.readHex(body, 17));
            m.put("BMS 软件版本号", ByteBufReader.readHex(body, 8));
            System.out.println(m);
        } finally {
            ReferenceCountUtil.release(buf);
            ReferenceCountUtil.release(slice);
            ReferenceCountUtil.release(body);
        }
    }


}
