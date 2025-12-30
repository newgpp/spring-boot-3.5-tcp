package com.felix.demo.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.ResourceLeakDetector;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;


@Component
public class NettyServer {

    private static final Logger log = LoggerFactory.getLogger(NettyServer.class);

    @Resource
    private NettyServerChannelInitializer nettyServerChannelInitializer;

    public void start(InetSocketAddress address) {
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap()
                    //设置两个线程组boosGroup和workerGroup
                    .group(bossGroup, workerGroup)
                    //设置服务端通道实现类型
                    .channel(NioServerSocketChannel.class)
                    .localAddress(address)
                    //编码解码
                    .childHandler(nettyServerChannelInitializer)
                    //服务端接受连接的队列长度，如果队列已满，客户端连接将被拒绝
                    .option(ChannelOption.SO_BACKLOG, 1024 * 1024)
                    //持长连接，2小时无数据激活心跳机制
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    //通过NoDelay禁用Nagle,使消息立即发出去，不用等待到一定的数据量才发出去
                    .childOption(ChannelOption.TCP_NODELAY, true);
            // 设置资源检测级别，用于得知内存泄漏位置
            ResourceLeakDetector.setLevel(ResourceLeakDetector.Level.ADVANCED);
            ChannelFuture future = bootstrap.bind(address).sync();
            if (future.isSuccess()) {
                log.info("netty start success, port：{}", address.getPort());
            } else {
                log.info("netty start fail");
            }
            //创建NioServerSocketChannel实例，这是一个父级Channel，监听端口等待有人发起连接请求
            //此父Channel接受到连接请求时，会自动创建子级NioSocketChannel实例。
            //这个子级Channel会使用.childHandler() 中定义的逻辑（nettyServerChannelInitializer），用于处理该客户端特定的数据读写、编解码和业务逻辑。
            Channel serverChannel = future.channel();
            log.info("=== ServerBootstrap option (parent channel) ===");
            serverChannel.config().getOptions().forEach((opt, val) ->
                    log.info("  {} = {}", opt, val));
            //保持主线程存活，确保 Netty 服务器可以持续在后台运行并监听连接，直到服务器被明确停止为止
            serverChannel.closeFuture().sync();
        } catch (Exception e) {
            log.error("An error occurred during the netty startup, error: ", e);
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }
}
