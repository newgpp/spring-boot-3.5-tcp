package com.felix.demo.server.bean;

public interface NettyConstant {

    String FRAME_UP = "UP";

    String FRAME_DOWN = "DOWN";

    String KEY_DEVICE_NO = "deviceNo";
    /**
     * 设备枪编号
     */
    String KEY_GUN_NO = "gunNo";

    /**
     * 起始标志位
     */
    byte START_FLAG = 0x68;

    /**
     * 最大的包序号
     */
    Integer MAX_PACKAGE_INDEX = 0xFFFF;

    /**
     * 交易流水号
     */
    String KEY_TRANSACTION_NO = "transactionNo";

    /**
     * 物理卡号
     */
    String KEY_PHYSICAL_CARD_NO = "physicalCardNo";

}
