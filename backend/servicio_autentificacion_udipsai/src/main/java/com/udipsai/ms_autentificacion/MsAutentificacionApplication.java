package com.udipsai.ms_autentificacion;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class MsAutentificacionApplication implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(MsAutentificacionApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(MsAutentificacionApplication.class, args);
    }

    @Override
    public void run(String... args) {
        logger.info("Iniciando servicio de autentificacion");
    }

}
