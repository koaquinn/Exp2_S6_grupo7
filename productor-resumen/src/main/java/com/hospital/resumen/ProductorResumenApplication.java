package com.hospital.resumen;

import com.hospital.resumen.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(AppProperties.class)
public class ProductorResumenApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductorResumenApplication.class, args);
    }
}
