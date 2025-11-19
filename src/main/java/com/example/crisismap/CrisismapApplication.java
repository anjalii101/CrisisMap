package com.example.crisismap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CrisismapApplication {

	public static void main(String[] args) {
		SpringApplication.run(CrisismapApplication.class, args);
	}

}
