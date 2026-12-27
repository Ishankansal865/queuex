package com.queuex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.queuex.service.RedisService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
@SpringBootApplication
@EnableScheduling
public class QueuexApplication {

	public static void main(String[] args) {
		SpringApplication.run(QueuexApplication.class, args);
	}


}
