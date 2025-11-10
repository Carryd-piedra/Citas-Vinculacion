package com.udipsai.ms_citas.config;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class PostgreSqlDataSourceConfig {
    @Bean
    @ConfigurationProperties("spring.datasource.postgresql")
    public DataSourceProperties postgreSqlDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource postgreSqlDataSource() {
        return postgreSqlDataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }
}
