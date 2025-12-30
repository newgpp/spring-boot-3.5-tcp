package com.felix.demo.server;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;


@Component
public class NettyServerRunner implements ApplicationRunner {

    @Resource
    private NettyServer nettyServer;

    @Value("${netty.port}")
    private Integer nettyPort;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        InetSocketAddress address = new InetSocketAddress("0.0.0.0", nettyPort);
        nettyServer.start(address);
    }
}
