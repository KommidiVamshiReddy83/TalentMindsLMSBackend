package com.hypergrid.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = "com.hypergrid.lms.entity")
public class HypergridLmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(HypergridLmsApplication.class, args);
	}


}
