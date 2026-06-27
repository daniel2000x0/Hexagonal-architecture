package com.hexagonal.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada de la aplicación Spring Boot. */
@SpringBootApplication
public class ProyectoApplication {

    public static void main(String[] args) {
        // Inicializa el contexto de Spring y arranca el servidor embebido.
        SpringApplication.run(ProyectoApplication.class, args);
    }

}
