package com.felix.demo.server;

import com.felix.demo.server.bean.NettyConstant;
import com.felix.demo.server.bean.NettyMessage;
import com.felix.demo.server.decoder.EYunChargeFrame;
import com.felix.demo.server.eventbus.event.*;
import io.netty.channel.*;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.Attribute;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.UUID;

import static com.felix.demo.server.bean.NettyConstant.KEY_DEVICE_NO;


@ChannelHandler.Sharable
@Component
@Slf4j
public class NettyServerHandler extends SimpleChannelInboundHandler<NettyMessage> {

    @Resource
    private ApplicationEventPublisher publisher;

    /**
     * 完成TCP三次握手建立TCP连接
     * 有客户端连接服务器会触发此函数
     *
     * @param ctx 通道
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        InetSocketAddress inSocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = inSocket.getAddress().getHostAddress();
        int clientPort = inSocket.getPort();
        ChannelId channelId = ctx.channel().id();
        log.info("客户端【{}】连接netty服务器[IP:{}--->PORT:{}]", channelId, clientIp, clientPort);
        super.channelActive(ctx);
    }

    /**
     * 完成TCP四次挥手终止TCP连接
     * 有客户端终止连接服务器会触发此函数
     *
     * @param ctx 通道
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        String deviceNo = ctx.channel().attr(ChannelCacheManager.DEVICE_NO_KEY).get();
        log.info("channelInactive-设备[{}]连接断开-unbindChannel", deviceNo != null ? deviceNo : "未登录");
        // 无论异常还是正常关闭，这里都会走到，再做一次清理（幂等安全）
        ChannelCacheManager.unbindChannel(ctx.channel());
        super.channelInactive(ctx);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof IdleStateEvent event) {
            Channel channel = ctx.channel();
            Attribute<String> attr = channel.attr(ChannelCacheManager.DEVICE_NO_KEY);
            String deviceNo = attr.get();
            if (deviceNo != null) {
                switch (event.state()) {
                    case READER_IDLE -> log.info("设备[{}] 读超时，channelId:{}", deviceNo, channel.id().asShortText());
                    case WRITER_IDLE -> log.info("设备[{}] 写超时，channelId:{}", deviceNo, channel.id().asShortText());
                    case ALL_IDLE -> log.info("设备[{}] 读写超时，channelId:{}", deviceNo, channel.id().asShortText());
                }
                log.info("设备[{}]空闲(IdleState)-主动踢设备下线，channelId:{}", deviceNo, channel.id().asShortText());
                ChannelCacheManager.unbindChannel(channel);
            }
            channel.close();
        }

    }

    /**
     * 发生异常会触发此函数
     *
     * @param ctx   通道信息
     * @param cause 异常原因
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        // 几乎所有异常都代表连接不可用了，直接清理并关闭
        Channel channel = ctx.channel();
        String deviceNo = channel.attr(ChannelCacheManager.DEVICE_NO_KEY).get();

        // 这些异常通常是“对方已经走了”，不用再打印完整堆栈，日志太多
        if (cause instanceof IOException
                || cause instanceof io.netty.handler.codec.DecoderException) {
            log.warn("设备[{}]连接异常关闭，channelId:{}，cause:{}", deviceNo, channel.id().asShortText(), cause.toString());
        } else {
            log.error("设备[{}]连接严重异常，channelId:{}， cause:{}", deviceNo, channel.id().asShortText(), cause.toString());
        }
        // 关键：必须在这里也 unbind，防止 channelInactive 因为某些原因没触发
        ChannelCacheManager.unbindChannel(ctx.channel());
        ctx.close();  // 确保关闭
    }

    /**
     * 有客户端发消息会触发此函数
     *
     * @param ctx          通道
     * @param nettyMessage 消息
     */
    @Override
    public void channelRead0(ChannelHandlerContext ctx, NettyMessage nettyMessage) {
        try {
            String logKey = UUID.randomUUID().toString();
            String originalData = nettyMessage.getOriginalData();
            // 2.0 获取消息类型
            byte frameType = nettyMessage.getFrameType();
            EYunChargeFrame eYunChargeFrame = EYunChargeFrame.fromFrameType(NettyConstant.FRAME_UP, frameType);
            if (eYunChargeFrame == null) {
                log.warn("Unknown frame type: 0x" + String.format("%02X", frameType));
                return;
            }
            log.debug("logKey=[{}], 原始数据: {}, 消息类型: {}", logKey, originalData, frameType);
            // 解析后的数据
            Map<String, Object> dataMap = nettyMessage.getDataMap();
            // 设备编号
            String deviceNo = (String) dataMap.get(KEY_DEVICE_NO);
            log.debug("Device-UP-Frame, frameType={}, deviceNo={}", eYunChargeFrame, deviceNo);

            switch (eYunChargeFrame) {
                //-------------------- 5.1上电流程 --------------------
                //1.<充电桩登录认证0x01> loop
                case UP_LOGIN -> publisher.publishEvent(new LoginEvent(this, ctx, deviceNo, nettyMessage));
                //4.<计费模型验证请求0x05> loop
                case UP_BILLING_MODEL_VERIFY ->
                        publisher.publishEvent(new BillingModelVerifyEvent(this, ctx, deviceNo, nettyMessage));
                //7.<计费模型请求0x09>
                case UP_BILLING_MODEL ->
                        publisher.publishEvent(new BillingModelEvent(this, ctx, deviceNo, nettyMessage));
                //9.<充电桩心跳包0x03>
                case UP_HEARTBEAT -> publisher.publishEvent(new HeartbeatEvent(this, ctx, deviceNo, nettyMessage));
                //-------------------- 5.2app充电 --------------------
                //10.<远程启机命令回复0x33>
                case UP_PLATFORM_CONTROL_CHARGE_START_RES ->
                        publisher.publishEvent(new PlatformControlChargeStartResEvent(this, ctx, deviceNo, nettyMessage));
                //12.<上传实时数据0x13>
                case UP_REALTIME_DATA ->
                        publisher.publishEvent(new OfflineDataEvent(this, ctx, deviceNo, nettyMessage));
                //18.<远程停机命令回复0x35>
                case DOWN_PLATFORM_CONTROL_CHARGE_END_RES ->
                        publisher.publishEvent(new PlatformControlChargeEndResEvent(this, ctx, deviceNo, nettyMessage));
                //22.<交易记录0x3B>
                case UP_TRANSACTION_RECORDS ->
                        publisher.publishEvent(new TransactionRecordsEvent(this, ctx, deviceNo, nettyMessage));
            }
        } catch (Throwable t) {// 必须用 Throwable，防止 Error 也漏掉
            // 关键：抓住异常，只记录日志，不让 Netty 关闭 Channel
            String deviceNo = ctx.channel().attr(ChannelCacheManager.DEVICE_NO_KEY).get();
            log.error("channelRead0 业务处理异常，设备[{}] 连接保持！异常消息已丢弃", deviceNo, t);
        }
    }


}
