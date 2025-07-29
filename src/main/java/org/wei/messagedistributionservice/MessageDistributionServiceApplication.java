package org.wei.messagedistributionservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MessageDistributionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageDistributionServiceApplication.class, args);
    }

}