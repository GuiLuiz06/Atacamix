package com.estoque.atacamix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(
        scanBasePackages = {"com.estoque.atacamix", "config"},
        exclude = {DataSourceAutoConfiguration.class}
)
public class AtacamixApplication {

    public static void main(String[] args) {
        SpringApplication.run(AtacamixApplication.class, args);
    }
}
