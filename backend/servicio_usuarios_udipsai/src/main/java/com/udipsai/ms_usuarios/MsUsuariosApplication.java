package com.udipsai.ms_usuarios;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class MsUsuariosApplication implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(MsUsuariosApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(MsUsuariosApplication.class, args);
    }

    @Override
    public void run(String... args) {
        logger.info("Iniciando aplicacion de usuarios");
    }
}
