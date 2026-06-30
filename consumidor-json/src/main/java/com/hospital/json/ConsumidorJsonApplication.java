package com.hospital.json;

import com.hospital.json.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class ConsumidorJsonApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConsumidorJsonApplication.class, args);
    }
}
