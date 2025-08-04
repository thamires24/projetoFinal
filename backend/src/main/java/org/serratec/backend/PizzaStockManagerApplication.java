package org.serratec.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PizzaStockManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PizzaStockManagerApplication.class, args);
	}

}
