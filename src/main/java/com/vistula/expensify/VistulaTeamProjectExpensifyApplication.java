package com.vistula.expensify;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VistulaTeamProjectExpensifyApplication {

	public static void main(String[] args) {
		System.out.println("DB_URL=[" + System.getenv("DB_URL") + "]");
		SpringApplication.run(VistulaTeamProjectExpensifyApplication.class, args);
	}

}
