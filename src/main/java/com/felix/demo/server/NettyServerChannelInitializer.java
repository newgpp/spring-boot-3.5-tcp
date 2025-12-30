package com.felix.demo.server;

import com.felix.demo.server.decoder.YunChargeDecoder;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;


@Component
public class NettyServerChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Resource
    private NettyServerHandler nettyServerHandler;

    @Override
    protected void initChannel(SocketChannel channel) {

        channel.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
        //IdleStateHandler 必须在所有可能消耗读事件的 Handler 之前
        channel.pipeline().addLast(new IdleStateHandler(60, 0, 0, TimeUnit.SECONDS));
        //inbound
        channel.pipeline().addLast(new LengthFieldBasedFrameDecoder(1024, 1, 1, 2, 0));
        channel.pipeline().addLast("decoder", new YunChargeDecoder());
        channel.pipeline().addLast(nettyServerHandler);
    }
}
