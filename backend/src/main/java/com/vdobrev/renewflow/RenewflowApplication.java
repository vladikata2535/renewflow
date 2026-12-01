package com.vdobrev.renewflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RenewflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(RenewflowApplication.class, args);
    }
}
