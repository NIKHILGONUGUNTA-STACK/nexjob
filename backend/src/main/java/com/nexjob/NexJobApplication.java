package com.nexjob;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NexJobApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexJobApplication.class, args);
    }
}
