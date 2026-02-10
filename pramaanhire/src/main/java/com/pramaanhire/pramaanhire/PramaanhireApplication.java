package com.pramaanhire.pramaanhire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PramaanhireApplication {

	public static void main(String[] args) {
		SpringApplication.run(PramaanhireApplication.class, args);
	}

}
