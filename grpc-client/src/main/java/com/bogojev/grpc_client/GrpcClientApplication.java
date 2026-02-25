package com.bogojev.grpc_client;

import com.bogojev.grpc_client.service.StockClientService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GrpcClientApplication implements CommandLineRunner {

	private final StockClientService service;

	public GrpcClientApplication(StockClientService service) {
		this.service = service;
	}

	public static void main(String[] args) {

		SpringApplication.run(GrpcClientApplication.class, args);

	}

	@Override
	public void run(String... args) throws Exception {

		service.updatePrice();
	}
}
