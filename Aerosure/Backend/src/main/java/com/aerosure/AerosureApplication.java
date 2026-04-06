package com.aerosure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class AerosureApplication {

	public static void main(String[] args) {
		SpringApplication.run(AerosureApplication.class, args);
	}
}
