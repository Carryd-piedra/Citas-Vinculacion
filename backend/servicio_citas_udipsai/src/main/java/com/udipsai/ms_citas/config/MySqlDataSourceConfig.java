package com.udipsai.ms_citas.config;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MySqlDataSourceConfig {
    @Bean
    @ConfigurationProperties("spring.datasource.mysql")
    public DataSourceProperties mySqlDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource mySqlDataSource() {
        return mySqlDataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }
}
