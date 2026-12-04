package com.billetera.bancos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Simula la API de un banco ficticio. La misma imagen se levanta 3 veces en docker-compose
 * (Banco Andino, Banco Pacífico y CooperaCafé); la variable BANCO_FORMATO decide qué API expone.
 */
@SpringBootApplication
public class BancosSimuladosApplication {
    public static void main(String[] args) {
        SpringApplication.run(BancosSimuladosApplication.class, args);
    }
}
