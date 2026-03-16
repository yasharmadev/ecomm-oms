package com.example.ecomm.oms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EcommOmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommOmsApplication.class, args);
	}

}

