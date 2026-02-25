package com.bogojev.grpc_client.config;

import com.bogojev.grpc.StockTradingServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcClientConfig {

    @Bean
    StockTradingServiceGrpc.StockTradingServiceBlockingStub stub(GrpcChannelFactory channels) {
        return StockTradingServiceGrpc.newBlockingStub(channels.createChannel("test"));
    }

    @Bean
    StockTradingServiceGrpc.StockTradingServiceStub stub2(GrpcChannelFactory channels) {
        return StockTradingServiceGrpc.newStub(channels.createChannel("stockService"));
    }
}
