package com.shade.morgue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MorgueApplication {

	public static void main(String[] args) {
		SpringApplication.run(MorgueApplication.class, args);
	}

}
