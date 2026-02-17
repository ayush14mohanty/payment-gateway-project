package com.PaymentGateway.payment.gateway.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PaymentGatewayProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentGatewayProjectApplication.class, args);
	}

}
