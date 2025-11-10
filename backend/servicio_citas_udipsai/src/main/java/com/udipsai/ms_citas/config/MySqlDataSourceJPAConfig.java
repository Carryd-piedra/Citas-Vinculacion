package com.udipsai.ms_citas.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.udipsai.ms_citas.persistence.mysql.repository", entityManagerFactoryRef = "mySqlEntityManagerFactory", transactionManagerRef = "mySqlTransactionManager")
public class MySqlDataSourceJPAConfig {
    @Bean
    public LocalContainerEntityManagerFactoryBean mySqlEntityManagerFactory(
            @Qualifier("mySqlDataSource") DataSource dataSource,
            EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(dataSource)
                .packages("com.udipsai.ms_citas.persistence.mysql.entity")
                .build();
    }

    @Bean
    public PlatformTransactionManager mySqlTransactionManager(
            @Qualifier("mySqlEntityManagerFactory") LocalContainerEntityManagerFactoryBean mySqlEntityManagerFactory) {
        return new JpaTransactionManager(mySqlEntityManagerFactory.getObject());
    }
}
