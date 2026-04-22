package com.LuvIsCode.groceryapi;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;

@SpringBootApplication
@EnableMongoAuditing
public class GroceryapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(GroceryapiApplication.class, args);
	}

	@Bean
	CommandLineRunner startupMessage(MongoTemplate mongoTemplate) {
		return args -> {
			System.out.println("Mongo database: " + mongoTemplate.getDb().getName());
			System.out.println("Let's go!!!!!");
		};
	}

}
