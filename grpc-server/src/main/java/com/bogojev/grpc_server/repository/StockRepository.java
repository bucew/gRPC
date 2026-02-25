package com.bogojev.grpc_server.repository;

import com.bogojev.grpc_server.entity.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StockRepository extends JpaRepository<StockEntity, Long> {
    Optional<StockEntity> findByStockName(String stockName);
}
