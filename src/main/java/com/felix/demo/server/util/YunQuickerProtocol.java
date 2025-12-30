package com.felix.demo.server.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static com.felix.demo.server.bean.NettyConstant.MAX_PACKAGE_INDEX;
import static com.felix.demo.server.bean.NettyConstant.START_FLAG;
import static com.felix.demo.server.decoder.EYunChargeFrame.*;


public class YunQuickerProtocol {

    /**
     * 序列号域即为数据包的发送顺序号，从 0 开始顺序增加，如是应答数据包，则与询问数据包
     * 序号保持一致，当桩与平台网络断开重新建立连接或者溢出后归 0。
     */
    public static int PACKAGE_INDEX = 0;

    /**
     * 编写帧校验位并重置指针位置
     *
     * @param byteBuf    响应数据
     * @param dataLength 数据长度
     */
    public static void writeByteCRCAndResetReadIndex(ByteBuf byteBuf, int dataLength) {
        // 校验位
        byteBuf.writeShortLE(CRC16Modbus.get(HexUtil.byteBufToBytes(byteBuf, dataLength)));
        // 重置 ByteBuf 读指针位置
        byteBuf.resetReaderIndex();
    }


    /**
     * 校准设备时间
     *
     * @param deviceNo 设备编号
     */
    public static ByteBuf updateDeviceTime(String deviceNo) {
        ByteBuf byteBuf = Unpooled.buffer();
        // 1.0 封装数据
        // 2.0 封装同步报文
        writeByteBufStart(byteBuf, 0x12, getPackageIndex(), DOWN_TIME_SYNC.getFrameType());
        byteBuf.writeBytes(HexUtil.decodeHex(deviceNo));
        byteBuf.writeBytes(HexUtil.decodeHex(Cp56Time2aUtil.date2HexStr(new Date())));
        writeByteCRCAndResetReadIndex(byteBuf, 0x12);
        return byteBuf;
    }

    /**
     * 添加报文的开始信息
     *
     * @param byteBuf      报文
     * @param dataLength   报文长度
     * @param packageIndex 包序号
     * @param frameType    帧类型
     */
    public static void writeByteBufStart(ByteBuf byteBuf, int dataLength, int packageIndex, byte frameType) {
        // 起始数据编写
        byteBuf.writeByte(START_FLAG);
        // 数据长度
        byteBuf.writeByte(dataLength);
        // 数据序号
        byteBuf.writeShortLE(packageIndex);
        // 加密标识
        byteBuf.writeByte(0x00);
        // 帧类型
        byteBuf.writeByte(frameType);
    }

    /**
     * 获取报序号
     *
     * @return 包序号
     */
    public synchronized static int getPackageIndex() {
        if (PACKAGE_INDEX >= MAX_PACKAGE_INDEX) {
            PACKAGE_INDEX = 0;
        } else {
            PACKAGE_INDEX++;
        }
        return PACKAGE_INDEX;
    }


    /**
     * 处理卡号信息
     *
     * @param cardNo 卡号
     * @return 不足16位，前面补0
     */
    private static String handleCard(String cardNo) {
        if (cardNo.length() < 16) {
            int zeroNum = 16 - cardNo.length();
            StringBuilder cardNoBuilder = new StringBuilder(cardNo);
            for (int i = 0; i < zeroNum; i++) {
                cardNoBuilder.insert(0, "0");
            }
            cardNo = cardNoBuilder.toString();
        }
        return cardNo;
    }


    //修改用户卡余额
    public static ByteBuf updateUserAmount(String deviceNo, int portNo, String cardNo, BigDecimal amount) {
        ByteBuf byteBuf = Unpooled.buffer();
        writeByteBufStart(byteBuf, 0x20, getPackageIndex(), DOWN_BALANCE_UPDATE.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        // 枪号
        byteBuf.writeByte(portNo);
        //卡号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(cardNo));
        //余额
        byteBuf.writeShortLE(amount.multiply(BigDecimal.valueOf(100.0)).intValue());
        writeByteCRCAndResetReadIndex(byteBuf, 0x20);
        return byteBuf;
    }

    /**
     * 读取实时监测数据
     *
     * @param deviceNo 设备号
     * @param gunNo    枪号
     */
    public static ByteBuf requestRealTimeData(String deviceNo, String gunNo) {
        //序列号域 = 2  加密标志 = 1  帧类型标志 = 1  消息体 = 7 +1
        int dataLength = 2 + 1 + 1 + 7 + 1;
        ByteBuf byteBuf = Unpooled.buffer();
        writeByteBufStart(byteBuf, dataLength, getPackageIndex(), DOWN_READ_OFFLINE_DATA.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        // 枪号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(gunNo));
        writeByteCRCAndResetReadIndex(byteBuf, dataLength);
        return byteBuf;
    }


    /**
     * 请求离线数据
     *
     * @param deviceNo 设备👌
     * @param cards    卡列表,卡号必须是8位
     */
    public static ByteBuf clearCardOfflineData(String deviceNo, List<String> cards) {
        int cardNosLength = 0;
        for (String card : cards) {
            cardNosLength = cardNosLength + card.length();
        }
        int dataLength = 4 + 2 + 2 + deviceNo.length() + cards.size() + cardNosLength;
        ByteBuf byteBuf = Unpooled.buffer();
        writeByteBufStart(byteBuf, dataLength, getPackageIndex(), DOWN_CARD_CLEAR.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        // 数量
        byteBuf.writeByte(cards.size());
        for (String card : cards) {
            byteBuf.writeBytes(ByteBufUtil.decodeHexDump(card));
        }
        writeByteCRCAndResetReadIndex(byteBuf, dataLength);
        return byteBuf;
    }

    /**
     * 离线卡数据查询
     *
     * @param deviceNo
     * @param cards
     */
    public static ByteBuf getCardOfflineData(String deviceNo, List<String> cards) {
        int cardNosLength = 0;
        for (String card : cards) {
            cardNosLength = cardNosLength + card.length();
        }
        int dataLength = 4 + 2 + 2 + deviceNo.length() + cards.size() + cardNosLength;
        ByteBuf byteBuf = Unpooled.buffer();
        writeByteBufStart(byteBuf, dataLength, getPackageIndex(), DOWN_CARD_QUERY.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        // 数量
        byteBuf.writeByte(cards.size());
        for (String card : cards) {
            byteBuf.writeBytes(ByteBufUtil.decodeHexDump(card));
        }
        writeByteCRCAndResetReadIndex(byteBuf, dataLength);
        return byteBuf;
    }

    /**
     * 设置最大参数
     *
     * @param deviceNo 设备ID
     * @param canWork  是否工作 0正常工作1禁止工作
     * @param maxPower 1BIN 表示 1%，最大 100%，最小30% 输入1到10
     */

    public static ByteBuf setDeviceWorkSetting(String deviceNo, int canWork, int maxPower) {
        ByteBuf byteBuf = Unpooled.buffer();
        writeByteBufStart(byteBuf, 26, getPackageIndex(), DOWN_PILE_WORK_PARAM_CONFIG.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        // 是否工作
        byteBuf.writeByte(canWork);
        // 最大输出功率
        byteBuf.writeByte(maxPower);
        writeByteCRCAndResetReadIndex(byteBuf, 26);
        return byteBuf;
    }

    /**
     * 远程重启
     *
     * @param deviceNo 设备号
     * @param type     0立即执行1空闲执行
     */
    public static ByteBuf reboot(String deviceNo, int type) {
        ByteBuf byteBuf = Unpooled.buffer();
        int dataLength = 2 + 1 + 1 + 7 + 1;
        writeByteBufStart(byteBuf, dataLength, getPackageIndex(), DOWN_REMOTE_RESTART.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        // 是否工作
        byteBuf.writeByte(type);
        writeByteCRCAndResetReadIndex(byteBuf, dataLength);
        return byteBuf;
    }

    /**
     * 远程更新
     *
     * @param deviceNo   设备号
     * @param deviceType 设备类型
     * @param power      0x01：直流，0x02：交流
     * @param remoteIP   升级服务器地址
     * @param port       升级服务器地址
     * @param username   用户名
     * @param password   密码
     * @param filePath   文件路径
     * @param control    执行控制 0x01：立即执行0x02：空闲执行
     * @param timeout    下载超时时间 分钟
     */
    public static ByteBuf update(String deviceNo, int deviceType, int power, String remoteIP, int port, String username, String password, String filePath, int control, int timeout) {
        ByteBuf byteBuf = Unpooled.buffer();
        addZero(remoteIP, 16);
        addZero(username, 16);
        addZero(password, 16);
        addZero(filePath, 32);
        writeByteBufStart(byteBuf, 62, getPackageIndex(), DOWN_REMOTE_UPDATE.getFrameType());
        // 设备编号
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(deviceNo));
        byteBuf.writeByte(deviceType);
        byteBuf.writeByte(power);
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(remoteIP));
        byteBuf.writeByte(port);
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(username));
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(password));
        byteBuf.writeBytes(ByteBufUtil.decodeHexDump(filePath));
        byteBuf.writeByte(control);
        byteBuf.writeByte(timeout);
        writeByteCRCAndResetReadIndex(byteBuf, 62);
        return byteBuf;
    }

    public static String addZero(String str, int needSize) {
        int zeroNum = needSize - str.length();
        for (int i = 0; i < zeroNum; i++) {
            str = str.concat("0");
        }
        return str;
    }


}
