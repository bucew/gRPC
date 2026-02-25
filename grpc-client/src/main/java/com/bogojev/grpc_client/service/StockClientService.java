package com.bogojev.grpc_client.service;

import com.bogojev.grpc.StockPriceUpdateRequest;
import com.bogojev.grpc.StockRequest;
import com.bogojev.grpc.StockResponse;
import com.bogojev.grpc.StockTradingServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
public class StockClientService {

    private final StockTradingServiceGrpc.StockTradingServiceBlockingStub stub;
    private final StockTradingServiceGrpc.StockTradingServiceStub stub2;

    public StockClientService(StockTradingServiceGrpc.StockTradingServiceBlockingStub stub, StockTradingServiceGrpc.StockTradingServiceStub stub2) {
        this.stub = stub;
        this.stub2 = stub2;
    }

    public StockResponse getStock(String stockName) {
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockName).build();
        return stub.getStockPrice(request);
    }

    public void subscribeToStock(String stockName) {
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockName).build();
        stub2.subscribeStock(request, new StreamObserver<>() {
            @Override
            public void onNext(StockResponse value) {
                System.out.println(value.toString());
            }

            @Override
            public void onError(Throwable t) {
                System.out.println(t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("DONE");
            }
        });
    }

    public void updatePrice() {
        final CountDownLatch finishLatch = new CountDownLatch(1);

        StreamObserver<StockResponse> responseObserver = new StreamObserver<>() {
            @Override
            public void onNext(StockResponse value) {
                System.out.println(value);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println(t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Updating completed.");
                finishLatch.countDown();
            }
        };

        StreamObserver<StockPriceUpdateRequest> clientStreaming = stub2.clientStreaming(responseObserver);

        try {
            for (int i = 0; i < 10; i++) {
                StockPriceUpdateRequest updateRequest = StockPriceUpdateRequest.newBuilder()
                        .setStockSymbol("GOOGL")
                        .setPrice(Math.random()*100)
                        .build();
                clientStreaming.onNext(updateRequest);
                System.out.println("Sent request no: " + i);
                TimeUnit.SECONDS.sleep(1);
            }
        } catch (Exception ex) {
            clientStreaming.onError(ex);
        }
        clientStreaming.onCompleted();

        try {
            finishLatch.await(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}