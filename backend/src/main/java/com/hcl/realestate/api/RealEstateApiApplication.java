package com.hcl.realestate.api;

import com.hcl.realestate.api.config.PlatformProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(PlatformProperties.class)
public class RealEstateApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RealEstateApiApplication.class, args);
    }
}
