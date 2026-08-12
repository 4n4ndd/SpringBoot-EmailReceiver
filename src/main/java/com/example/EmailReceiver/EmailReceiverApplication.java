package com.example.EmailReceiver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EmailReceiverApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmailReceiverApplication.class, args);
	}

}
