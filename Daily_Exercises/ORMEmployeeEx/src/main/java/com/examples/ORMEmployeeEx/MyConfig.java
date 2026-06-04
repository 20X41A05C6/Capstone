package com.examples.ORMEmployeeEx;

import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@ComponentScan("com.examples.ORMEmployeeEx")
public class MyConfig {

    @Bean
    public DataSource dataSource() {

        DriverManagerDataSource ds =
                new DriverManagerDataSource();

        ds.setDriverClassName(
                "com.mysql.cj.jdbc.Driver");

        ds.setUrl(
                "jdbc:mysql://localhost:3306/Empdemo");

        ds.setUsername("root");

        ds.setPassword("password");

        return ds;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory() {

        LocalSessionFactoryBean sf =
                new LocalSessionFactoryBean();

        sf.setDataSource(dataSource());

        sf.setPackagesToScan(
                "com.examples.ORMEmployeeEx");

        sf.setHibernateProperties(
                hibernateProperties());

        return sf;
    }

    private Properties hibernateProperties() {

        Properties prop = new Properties();

        prop.put(
                "hibernate.dialect",
                "org.hibernate.dialect.MySQL8Dialect");

        prop.put(
                "hibernate.show_sql",
                "true");

        prop.put(
                "hibernate.hbm2ddl.auto",
                "update");

        return prop;
    }

    @Bean
    public HibernateTransactionManager
    transactionManager() {

        HibernateTransactionManager tx =
                new HibernateTransactionManager();

        tx.setSessionFactory(
                sessionFactory().getObject());

        return tx;
    }
}