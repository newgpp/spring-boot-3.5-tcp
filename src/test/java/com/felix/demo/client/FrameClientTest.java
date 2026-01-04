package com.felix.demo.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

@Slf4j
public class FrameClientTest {

    public static final String SERVER_HOST = "127.0.0.1";
    public static final int SERVER_PORT = 10062;

    @Test
    public void login_should_success() {
        EventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
                            ch.pipeline().addLast(new ClientHandler());
                        }
                    });

            ChannelFuture future = b.connect(SERVER_HOST, SERVER_PORT).sync();
            Channel channel = future.channel();

            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("6822010000012025101700000101011056312e362e312e30000000000000000000000000be20")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("6822010000012025101700000101011056312e36")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("2e312e30000000000000000000000000be20680D00010003")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("2025101700000101006890680D000100032025101700000101006890")));
            TimeUnit.SECONDS.sleep(5);

            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("error: ", e);
        } finally {
            group.shutdownGracefully();
        }
    }


    @Test
    public void login_01_should_success() {
        EventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
                            ch.pipeline().addLast(new ClientHandler());
                        }
                    });

            ChannelFuture future = b.connect(SERVER_HOST, SERVER_PORT).sync();
            Channel channel = future.channel();

            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("6822010000012025101700000101011056312e362e312e30000000000000000000000000be20")));

            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("error: ", e);
        } finally {
            group.shutdownGracefully();
        }
    }


    @Test
    public void heartbeat_should_success() {
        EventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
                            ch.pipeline().addLast(new ClientHandler());
                        }
                    });

            ChannelFuture future = b.connect("36.111.33.215", SERVER_PORT).sync();
            Channel channel = future.channel();

            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("6840c1000013202510170000010125102208533100092025101700000101030001fc0800003200000000000000000032020000006400000000000000000000000000a5b4")));
            TimeUnit.SECONDS.sleep(5);
            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("error: ", e);
        } finally {
            group.shutdownGracefully();
        }
    }

    @Test
    public void half_or_packet_should_success() {
        EventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
                            ch.pipeline().addLast(new ClientHandler());
                        }
                    });

            ChannelFuture future = b.connect(SERVER_HOST, SERVER_PORT).sync();
            Channel channel = future.channel();

            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("6822010000012025102300000100021052312e372e322e3800000000000000000000000003cf")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("680D000100033201020000000101006890")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("680D000100033201020000000101006890")));
            //半包 粘包
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("6822010000012025102300000100021052312e")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("372e322e3800000000000000000000000003cf")));
            TimeUnit.SECONDS.sleep(5);
            channel.writeAndFlush(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump("680D000100033201020000000101006890680D000100033201020000000101006890")));


            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("error: ", e);
        } finally {
            group.shutdownGracefully();
        }
    }


}
