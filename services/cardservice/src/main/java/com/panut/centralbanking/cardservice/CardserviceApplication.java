package com.panut.centralbanking.cardservice;

import com.panut.centralbanking.cardservice.application.cards.utils.CardIndexGenerator;
import com.panut.centralbanking.cardservice.application.cards.utils.CardInfoGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.ReactiveUserDetailsServiceAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(exclude = {UserDetailsServiceAutoConfiguration.class,
ReactiveUserDetailsServiceAutoConfiguration.class})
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
