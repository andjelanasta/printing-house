package com.example.backend.db;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class DB {
    @Bean
    public static DataSource source(){
        DriverManagerDataSource dmds = new DriverManagerDataSource();
        dmds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dmds.setUrl(env("DB_URL", "jdbc:mysql://localhost:3306/printing_house"));
        dmds.setUsername(env("DB_USERNAME", "root"));
        dmds.setPassword(env("DB_PASSWORD", ""));

        return dmds;
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null ? value : defaultValue;
    }
}
