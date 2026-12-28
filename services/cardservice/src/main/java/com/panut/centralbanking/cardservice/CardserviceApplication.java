package com.panut.centralbanking.cardservice;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CardserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CardserviceApplication.class, args);
	}


	@Bean
	public CommandLineRunner init() {
		return args -> {

			System.out.println("Card Service Started////////////////////////////");
		};
	}
}
