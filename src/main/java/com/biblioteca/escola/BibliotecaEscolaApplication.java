package com.biblioteca.escola;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BibliotecaEscolaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliotecaEscolaApplication.class, args);
    }
}
