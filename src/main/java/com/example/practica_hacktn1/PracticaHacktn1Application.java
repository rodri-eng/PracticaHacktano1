package com.example.practica_hacktn1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PracticaHacktn1Application {

    public static void main(String[] args) {
        SpringApplication.run(PracticaHacktn1Application.class, args);
    }

}
