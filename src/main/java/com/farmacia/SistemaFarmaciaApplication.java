package com.farmacia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync  // Necessário para auditoria assíncrona
public class SistemaFarmaciaApplication {
    public static void main(String[] args) {
        SpringApplication.run(SistemaFarmaciaApplication.class, args);
    }
}

