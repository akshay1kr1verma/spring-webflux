package com.akshay.reactiveprogramming.config;

import io.netty.channel.ChannelOption;
import org.springframework.boot.reactor.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.netty.resources.LoopResources;

import java.time.Duration;

@Configuration
public class ProductionNettyConfig {

    @Bean
    public WebServerFactoryCustomizer<NettyReactiveWebServerFactory> nettyCustomizer() {
        return factory -> {
            // 1 worker thread per CPU core; preferNative = true uses epoll on Linux
            int cores = Runtime.getRuntime().availableProcessors();
            LoopResources loopResources = LoopResources.create("http-nio", 1, cores, true);

            factory.addServerCustomizers(httpServer -> httpServer
                    .runOn(loopResources)
                    // OS TCP SYN backlog queue for sudden traffic bursts
                    .option(ChannelOption.SO_BACKLOG, 4096)
                    // Disable Nagle's algorithm for low-latency small JSON payloads
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    // Enable TCP keep-alive probes
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    // Close idle client connections to free file descriptors
                    .idleTimeout(Duration.ofSeconds(60))
                    // Prevent Slowloris attacks by capping header read time
                    .readTimeout(Duration.ofSeconds(15))
                    // Cap total request duration
                    .requestTimeout(Duration.ofSeconds(30))
                    // Limit max incoming HTTP request size (e.g., 2 MB)
                    .httpRequestDecoder(spec -> spec.maxInitialLineLength(8192)
                            .maxHeaderSize(16384)
                            .maxChunkSize(65536))
            );
        };
    }
}

