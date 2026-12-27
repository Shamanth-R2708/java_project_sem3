package com.oota;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Entry point. Starts the web server, the REST API and the front end together. */
@SpringBootApplication
@EnableScheduling
public class OotaApplication {
    public static void main(String[] args) {
        SpringApplication.run(OotaApplication.class, args);
    }
}
