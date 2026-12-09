package com.estoque.atacamix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
        scanBasePackages = {"com.estoque.atacamix", "config"},
        exclude = {DataSourceAutoConfiguration.class}
)
@EnableJpaRepositories(basePackages = "com.estoque.atacamix.repository")
public class AtacamixApplication {

    public static void main(String[] args) {
        SpringApplication.run(AtacamixApplication.class, args);
    }
}
