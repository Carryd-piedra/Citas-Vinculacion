package com.udipsai.ms_citas.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.udipsai.ms_citas.persistence.postgresql.repository", entityManagerFactoryRef = "postgreSqlEntityManagerFactory", transactionManagerRef = "postgreSqlTransactionManager")
public class PostgreSqlDataSourceJPAConfig {
    @Bean(name = "postgreSqlEntityManagerFactory")
    @Primary
    public LocalContainerEntityManagerFactoryBean postgreSqlEntityManagerFactory(
            @Qualifier("postgreSqlDataSource") DataSource dataSource,
            EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(dataSource)
                .packages("com.udipsai.ms_citas.persistence.postgresql.entity")
                .build();
    }

    @Bean
    public PlatformTransactionManager postgreSqlTransactionManager(
            @Qualifier("postgreSqlEntityManagerFactory") LocalContainerEntityManagerFactoryBean postgreSqlEntityManagerFactory) {
        return new JpaTransactionManager(postgreSqlEntityManagerFactory.getObject());
    }
}
