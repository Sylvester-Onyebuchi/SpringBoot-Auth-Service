package com.sylvester.auth_implementation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SpringAuthService {

	public static void main(String[] args) {
		SpringApplication.run(SpringAuthService.class, args);
	}


}
