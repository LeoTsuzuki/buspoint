package com.buspoint;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
@EnableScheduling
public class BuspointApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuspointApplication.class, args);
    }

    @PostConstruct
    void fuso() { TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo")); }

}
