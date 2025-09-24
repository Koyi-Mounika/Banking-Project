package com.example.simplebanking.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "Repository")
@EntityScan(basePackages = "Entity")
@ComponentScan(basePackages = {"Controller", "Service", "Repository", "Entity","Config","DTO","Security"})
public class SimplebankingSpringbootApplication {

	public static void main(String[] args) {

		SpringApplication.run(SimplebankingSpringbootApplication.class, args);
	}






}
