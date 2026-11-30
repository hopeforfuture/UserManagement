package com.src.locationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
@EnableFeignClients
public class LocationserviceApplication {

	public static void main(String[] args) {

		SpringApplication.run(LocationserviceApplication.class, args);
		System.out.println("Location service application started");
	}

}
