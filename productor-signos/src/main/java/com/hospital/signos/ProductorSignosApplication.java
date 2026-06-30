package com.hospital.signos;

import com.hospital.signos.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class ProductorSignosApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductorSignosApplication.class, args);
    }
}
