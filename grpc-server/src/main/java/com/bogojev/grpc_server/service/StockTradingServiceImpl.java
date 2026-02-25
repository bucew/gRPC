package com.bogojev.grpc_server.service;

import com.bogojev.grpc.StockPriceUpdateRequest;
import com.bogojev.grpc.StockRequest;
import com.bogojev.grpc.StockResponse;
import com.bogojev.grpc.StockTradingServiceGrpc;
import com.bogojev.grpc_server.entity.StockEntity;
import com.bogojev.grpc_server.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@GrpcService
public class StockTradingServiceImpl extends StockTradingServiceGrpc.StockTradingServiceImplBase {

    private final StockRepository stockRepository;

    public StockTradingServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void getStockPrice(StockRequest request, StreamObserver<StockResponse> responseObserver) {

        String stockName = request.getStockSymbol();

        //get stock entity
        StockEntity stock = stockRepository.findByStockName(stockName)
                .orElseThrow(() -> new RuntimeException("stock doesnt exist!"));

        //map to grpc response using generated builder
        StockResponse stockResponse = StockResponse.newBuilder()
                .setPrice(stock.getPrice())
                .setStockSymbol(stock.getStockName())
                .setTimestamp(stock.getLastUpdated().toString())
                .build();

        //return response
        responseObserver.onNext(stockResponse);

        //"close" stream/connection
        responseObserver.onCompleted();
    }

    @Override
    public void subscribeStock(StockRequest request, StreamObserver<StockResponse> responseObserver) {
        double value = 0.00;
        try {
            for (int i = 0; i < 10; i++) {
                double randomValue = -50 + (Math.random() * 100);
                value += randomValue;
                StockResponse stockResponse = StockResponse.newBuilder()
                        .setPrice(value)
                        .setStockSymbol(request.getStockSymbol())
                        .setTimestamp(Instant.now().toString())
                        .build();
                responseObserver.onNext(stockResponse);
                TimeUnit.SECONDS.sleep(1);
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            responseObserver.onError(new RuntimeException("sum thin wong!"));
        }
    }

    @Override
    public StreamObserver<StockPriceUpdateRequest> clientStreaming(StreamObserver<StockResponse> responseObserver) {

        return new StreamObserver<>() {

            StockEntity stock;

            @Override
            public void onNext(StockPriceUpdateRequest value) {
                System.out.println("NEW price: " + value.getPrice());
                stock = stockRepository.findByStockName(value.getStockSymbol())
                        .orElseThrow(() -> new RuntimeException("stock doestn exist"));
                stock.setPrice(value.getPrice());
                stockRepository.save(stock);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println(t.getMessage());
            }

            @Override
            public void onCompleted() {
                StockResponse stockResponse = StockResponse.newBuilder()
                        .setStockSymbol(stock.getStockName())
                        .setPrice(stock.getPrice())
                        .setTimestamp(stock.getLastUpdated().toString())
                        .build();
                responseObserver.onNext(stockResponse);
                responseObserver.onCompleted();
            }
        };
    }
}
