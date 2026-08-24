package com.oseor.daba;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DabaApplication {

	public static void main(String[] args) {
		SpringApplication.run(DabaApplication.class, args);
	}

}
