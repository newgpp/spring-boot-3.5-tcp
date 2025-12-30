package com.felix.demo.server.eventbus.event;

import com.felix.demo.server.bean.NettyMessage;
import io.netty.channel.ChannelHandlerContext;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Setter
@Getter
public class OfflineDataEvent extends ApplicationEvent {

    private ChannelHandlerContext ctx;
    private String deviceNo;
    private NettyMessage nettyMessage;


    public OfflineDataEvent(Object source) {
        super(source);
    }

    public OfflineDataEvent(Object source, ChannelHandlerContext ctx, String deviceNo, NettyMessage nettyMessage) {
        super(source);
        this.deviceNo = deviceNo;
        this.ctx = ctx;
        this.nettyMessage = nettyMessage;
    }
}
