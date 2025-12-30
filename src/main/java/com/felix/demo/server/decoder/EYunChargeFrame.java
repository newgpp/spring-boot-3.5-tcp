package com.felix.demo.server.decoder;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

import static com.felix.demo.server.bean.NettyConstant.FRAME_DOWN;
import static com.felix.demo.server.bean.NettyConstant.FRAME_UP;

@Getter
public enum EYunChargeFrame {

    UP_LOGIN((byte) 0x01, FRAME_UP, "充电桩登录认证"),
    DOWN_LOGIN_RES((byte) 0x02, FRAME_DOWN, "登录认证应答"),
    UP_HEARTBEAT((byte) 0x03, FRAME_UP, "充电桩心跳包"),
    DOWN_HEARTBEAT_RES((byte) 0x04, FRAME_DOWN, "心跳包应答"),
    UP_BILLING_MODEL_VERIFY((byte) 0x05, FRAME_UP, "计费模型验证请求"),
    DOWN_BILLING_MODEL_VERIFY_RES((byte) 0x06, FRAME_DOWN, "计费模型验证请求应答"),
    UP_BILLING_MODEL((byte) 0x09, FRAME_UP, "充电桩计费模型请求"),
    DOWN_BILLING_MODEL_RES((byte) 0x0A, FRAME_DOWN, "计费模型请求应答"),

    DOWN_READ_OFFLINE_DATA((byte) 0x12, FRAME_DOWN, "读取实时监测数据"),
    UP_REALTIME_DATA((byte) 0x13, FRAME_UP, "离线监测数据"),
    UP_CHARGE_HANDSHAKE((byte) 0x15, FRAME_UP, "充电握手"),
    UP_PARAM_CONFIG((byte) 0x17, FRAME_UP, "参数配置"),
    UP_CHARGE_END((byte) 0x19, FRAME_UP, "充电结束"),
    UP_ERROR_MESSAGE((byte) 0x1B, FRAME_UP, "错误报文"),
    UP_CHARGE_BMS_END((byte) 0x1D, FRAME_UP, "充电阶段BMS中止"),
    UP_CHARGE_CHARGER_END((byte) 0x21, FRAME_UP, "充电阶段充电机中止"),
    UP_CHARGE_BMS_CHARGES_OUTPUT((byte) 0x23, FRAME_UP, "充电过程BMS需求、充电机输出"),
    UP_CHARGE_BMS_INFO((byte) 0x25, FRAME_UP, "充电过程BMS信息"),

    UP_PILE_REQ_POWER_ON((byte) 0x31, FRAME_UP, "充电桩主动申请启动充电"),
    DOWN_PLATFORM_CONFIRM_CHARGE((byte) 0x32, FRAME_DOWN, "运营平台确认启动充电"),
    UP_PLATFORM_CONTROL_CHARGE_START_RES((byte) 0x33, FRAME_UP, "远程启机命令回复"),
    DOWN_PLATFORM_CONTROL_CHARGE_START((byte) 0x34, FRAME_DOWN, "运营平台远程控制启机"),
    DOWN_PLATFORM_CONTROL_CHARGE_END_RES((byte) 0x35, FRAME_UP, "远程停机命令回复"),
    DOWN_PLATFORM_CONTROL_CHARGE_END((byte) 0x36, FRAME_DOWN, "运营平台远程停机"),
    UP_TRANSACTION_RECORDS((byte) 0x3B, FRAME_UP, "交易记录"),

    DOWN_TRANSACTION_RECORDS_CONFIRM((byte) 0x40, FRAME_DOWN, "交易记录确认"),
    UP_BALANCE_UPDATE_RES((byte) 0x41, FRAME_UP, "余额更新应答"),
    DOWN_BALANCE_UPDATE((byte) 0x42, FRAME_DOWN, "远程账户余额更新"),
    UP_CARD_SYNC_RES((byte) 0x43, FRAME_UP, "卡数据同步应答"),
    DOWN_CARD_SYNC((byte) 0x44, FRAME_DOWN, "离线卡数据同步"),
    UP_CARD_CLEAR_RES((byte) 0x45, FRAME_UP, "离线卡数据清除应答"),
    DOWN_CARD_CLEAR((byte) 0x46, FRAME_DOWN, "离线卡数据清除"),
    UP_CARD_QUERY_RES((byte) 0x47, FRAME_UP, "离线卡数据查询应答"),
    DOWN_CARD_QUERY((byte) 0x48, FRAME_DOWN, "离线卡数据查询"),

    UP_PILE_WORK_PARAM_CONFIG_RES((byte) 0x51, FRAME_UP, "充电桩工作参数设置应答"),
    DOWN_PILE_WORK_PARAM_CONFIG((byte) 0x52, FRAME_DOWN, "充电桩工作参数设置"),
    DOWN_TIME_SYNC_RES((byte) 0x55, FRAME_UP, "对时设置应答"),
    DOWN_TIME_SYNC((byte) 0x56, FRAME_DOWN, "对时设置"),
    DOWN_BILLING_MODEL_VERIFY((byte) 0x57, FRAME_UP, "计费模型应答"),
    DOWN_BILLING_MODEL_SETTING((byte) 0x58, FRAME_DOWN, "计费模型设置"),

    UP_LOCK_DATA((byte) 0x61, FRAME_UP, "地锁数据上送（充电桩上送）"),
    DOWN_CONTROL_LOCK_UP_DOWN((byte) 0x62, FRAME_DOWN, "遥控地锁升锁与降锁命令（下行）"),
    UP_PILE_RETURN_DATA((byte) 0x63, FRAME_UP, "充电桩返回数据（上行）"),

    UP_REMOTE_RESTART_RES((byte) 0x91, FRAME_UP, "远程重启应答"),
    DOWN_REMOTE_RESTART((byte) 0x92, FRAME_DOWN, "远程重启"),
    UP_REMOTE_UPDATE_RES((byte) 0x93, FRAME_UP, "远程更新应答"),
    DOWN_REMOTE_UPDATE((byte) 0x94, FRAME_DOWN, "远程更新"),

    UP_PILE_MERGE_CHARGE_REQ((byte) 0xA1, FRAME_UP, "充电桩主动申请并充充电"),
    DOWN_PILE_MERGE_CHARGE_REQ_CONFIRM((byte) 0xA2, FRAME_DOWN, "运营平台确认并充启动充电"),
    DOWN_PILE_MERGE_CHARGE_START_RES((byte) 0xA3, FRAME_DOWN, "远程并充启机命令回复"),
    UP_PILE_MERGE_CHARGE_START((byte) 0xA4, FRAME_UP, "运营平台远程控制并充启机");

    private final byte frameType;
    private final String frameDirection;
    private final String frameDesc;

    EYunChargeFrame(byte frameType, String frameDirection, String frameDesc) {
        this.frameType = frameType;
        this.frameDirection = frameDirection;
        this.frameDesc = frameDesc;
    }

    // 可选：通过 frameType 查找枚举
    public static EYunChargeFrame fromFrameType(String frameDirection, byte frameType) {
        return Arrays.stream(values())
                .filter(x -> Objects.equals(frameDirection, x.frameDirection))
                .filter(x -> Objects.equals(frameType, x.frameType))
                .findAny()
                .orElse(null);
    }
}