package com.aakrit.budgetbud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
		"com.aakrit.budgetbud",
		"config",
		"controller",
		"service",
		"model",
		"repository",
		"worker",
		"pipeline"
})
@EntityScan(basePackages = "model")
@EnableJpaRepositories(basePackages = "repository")
@EnableScheduling
public class BudgetBudApplication {
	public static void main(String[] args) {
		SpringApplication.run(BudgetBudApplication.class, args);
	}
}
