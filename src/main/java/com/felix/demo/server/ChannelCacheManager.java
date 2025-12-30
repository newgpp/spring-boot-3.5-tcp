package com.felix.demo.server;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChannelCacheManager {

    private static final Logger log = LoggerFactory.getLogger(ChannelCacheManager.class);

    // 绑定：deviceNo ↔ Channel
    private static final ConcurrentHashMap<String, Channel> DEVICE_CHANNEL_MAP = new ConcurrentHashMap<>(0xFF);

    // 用于在 Channel 上绑定设备号
    public static final AttributeKey<String> DEVICE_NO_KEY = AttributeKey.valueOf("deviceNo");

    private ChannelCacheManager() {
    }

    // ============== 外部工具方法 ==============

    /**
     * 绑定设备号与 Channel（通常在登录成功后调用）
     */
    public static void bindChannel(String deviceNo, Channel channel) {
        if (deviceNo == null || channel == null) {
            return;
        }
        // 踢掉旧连接（同设备只能一个在线）
        Channel oldChannel = DEVICE_CHANNEL_MAP.put(deviceNo, channel);
        if (oldChannel != null && oldChannel.isActive() && oldChannel != channel) {
            log.info("设备[{}]重复登录，踢掉旧连接: {}", deviceNo, oldChannel.id().asShortText());
            oldChannel.close();
        }
        channel.attr(DEVICE_NO_KEY).set(deviceNo);

        log.info("设备[{}]上线，channelId: {}", deviceNo, channel.id().asShortText());
    }

    /**
     * 解绑（内部调用，Handler 中关闭时会自动触发）
     */
    public static void unbindChannel(Channel channel) {
        if (channel == null) return;
        String deviceNo = channel.attr(DEVICE_NO_KEY).get();
        if (deviceNo != null) {
            Channel removed = DEVICE_CHANNEL_MAP.remove(deviceNo);
            if (removed != null) {
                log.info("设备[{}]下线，channelId: {}", deviceNo, channel.id().asShortText());
            }
        }
        channel.attr(DEVICE_NO_KEY).set(null);
    }

    /**
     * 根据设备号获取 Channel
     */
    public static Channel getChannel(String deviceNo) {
        return DEVICE_CHANNEL_MAP.get(deviceNo);
    }

    /**
     * 获取所有在线设备（只读副本）
     */
    public static Map<String, Channel> getAllChannels() {
        return Collections.unmodifiableMap(DEVICE_CHANNEL_MAP);
    }

    public static int getChannelSize() {
        return DEVICE_CHANNEL_MAP.size();
    }

    /**
     * 服务端主动下发消息
     */
    public static void channelWrite(String deviceNo, ByteBuf msg) {
        if (msg == null) {
            log.warn("服务端响应空的消息");
            return;
        }

        try {
            Channel channel = getChannel(deviceNo);
            if (channel != null && channel.isActive()) {
                channel.writeAndFlush(msg)
                        .addListener(f -> {
                            if (!f.isSuccess()) {
                                log.error("下发消息失败 deviceNo: {}, 释放msg: {}", deviceNo, ByteBufUtil.hexDump(msg), f.cause());
                                ReferenceCountUtil.safeRelease(msg);
                            }
                        });
            } else {
                log.warn("通道[{}]不存在或已离线 释放msg: {}", deviceNo, ByteBufUtil.hexDump(msg));
                ReferenceCountUtil.safeRelease(msg);
            }
        } catch (Exception e) {
            log.error("channelWrite异常 deviceNo: {}, 释放msg: {}, e: ", deviceNo, ByteBufUtil.hexDump(msg), e);
            ReferenceCountUtil.safeRelease(msg);
        }
    }
}