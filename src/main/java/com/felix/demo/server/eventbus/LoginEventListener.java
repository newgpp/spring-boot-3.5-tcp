package com.felix.demo.server.eventbus;

import com.felix.demo.server.ChannelCacheManager;
import com.felix.demo.server.bean.NettyMessage;
import com.felix.demo.server.decoder.EYunChargeFrame;
import com.felix.demo.server.eventbus.event.LoginEvent;
import com.felix.demo.server.util.YunQuickerProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoginEventListener {

    @EventListener
    public void handleLoginEvent(LoginEvent event) {

        System.out.println(event.getNettyMessage().getDataMap());

        String deviceNo = event.getDeviceNo();
        ChannelHandlerContext ctx = event.getCtx();
        NettyMessage nettyMessage = event.getNettyMessage();
        //缓存通信通道
        ChannelCacheManager.bindChannel(deviceNo, ctx.channel());

        //channel管理 使用 pool direct memory
        ByteBuf byteBuf = ctx.alloc().directBuffer(0x20);
        YunQuickerProtocol.writeByteBufStart(byteBuf, 12, nettyMessage.getPackageIndex(), EYunChargeFrame.DOWN_LOGIN_RES.getFrameType());
        byteBuf.writeBytes(event.getDeviceNo().getBytes());
        if (true) {
            // 登录结果 0x00：登陆成功
            byteBuf.writeByte(0x00);
            log.info("设备 [{}] 登录认证请求，登录成功", deviceNo);
        } else {
            // 登录结果 0x01：登陆失败
            byteBuf.writeByte(0x01);
            log.error("设备 [{}] 登录认证请求，登录失败", deviceNo);
        }
        // 编写CRC校验并重置读位置
        YunQuickerProtocol.writeByteCRCAndResetReadIndex(byteBuf, 12);
        ChannelCacheManager.channelWrite(deviceNo, byteBuf);
    }
}
