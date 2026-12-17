package com.warrantyvault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class WarrantyVaultApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarrantyVaultApplication.class, args);
    }

    @Bean
    ApplicationRunner checkDatabaseConfig(Environment env) {
        return args -> {
            System.out.println("DATABASE URL: "
                    + env.getProperty("spring.datasource.url"));
            System.out.println("DATABASE USER: "
                    + env.getProperty("spring.datasource.username"));
        };
    }
}