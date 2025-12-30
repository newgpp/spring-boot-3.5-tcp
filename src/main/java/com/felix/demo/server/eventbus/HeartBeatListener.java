package com.felix.demo.server.eventbus;

import com.felix.demo.server.ChannelCacheManager;
import com.felix.demo.server.bean.NettyMessage;
import com.felix.demo.server.decoder.EYunChargeFrame;
import com.felix.demo.server.eventbus.event.HeartbeatEvent;
import com.felix.demo.server.util.YunQuickerProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.felix.demo.server.bean.NettyConstant.KEY_GUN_NO;

@Slf4j
@Component
public class HeartBeatListener {

    @EventListener
    public void handleLoginEvent(HeartbeatEvent event) {
        String deviceNo = event.getDeviceNo();
        ChannelHandlerContext ctx = event.getCtx();
        NettyMessage nettyMessage = event.getNettyMessage();
        //缓存channel
        ChannelCacheManager.bindChannel(deviceNo, ctx.channel());
        //响应0x04
        ByteBuf byteBuf = ctx.alloc().directBuffer(0x20);
        YunQuickerProtocol.writeByteBufStart(byteBuf, 0x0D, nettyMessage.getPackageIndex(), EYunChargeFrame.DOWN_HEARTBEAT_RES.getFrameType());
        byteBuf.writeBytes(deviceNo.getBytes());
        Map<String, Object> dataMap = nettyMessage.getDataMap();
        log.info("HeartbeatEvent.NettyMessage.dataMap: {}", dataMap);
        byteBuf.writeByte(Integer.parseInt((String) dataMap.get(KEY_GUN_NO)));
        byteBuf.writeByte(0x00);
        YunQuickerProtocol.writeByteCRCAndResetReadIndex(byteBuf, 0x0D);
        ChannelCacheManager.channelWrite(deviceNo, byteBuf);
    }
}
