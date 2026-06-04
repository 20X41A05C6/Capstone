package com.examples.ORMDemo;

import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.examples.ORMDemo.dao.EmployeeDaoImpl;

@Configuration
@EnableTransactionManagement
@ComponentScan("com.examples.ORMDemo")
public class MyConfig {

    @Bean
    public DataSource dataSource() {

        DriverManagerDataSource dataSource =
                new DriverManagerDataSource();

        dataSource.setDriverClassName(
                "com.mysql.cj.jdbc.Driver");

        dataSource.setUrl(
                "jdbc:mysql://localhost:3306/demo");

        dataSource.setUsername("root");
        dataSource.setPassword("password");

        return dataSource;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory() {

        LocalSessionFactoryBean sessionFactory =
                new LocalSessionFactoryBean();

        sessionFactory.setDataSource(dataSource());

        sessionFactory.setPackagesToScan(
                "com.examples.ORMDemo");

        sessionFactory.setHibernateProperties(
                hibernateProperties());

        return sessionFactory;
    }

    private Properties hibernateProperties() {

        Properties propobj = new Properties();

        propobj.put(
                "hibernate.dialect",
                "org.hibernate.dialect.MySQL8Dialect");

        propobj.put("hibernate.show_sql", "true");

        propobj.put("hibernate.hbm2ddl.auto", "update");

        return propobj;
    }

    @Bean
    public HibernateTransactionManager transactionManager() {

        HibernateTransactionManager txManager =
                new HibernateTransactionManager();

        txManager.setSessionFactory(
                sessionFactory().getObject());

        return txManager;
    }
    
    // DAO Bean
    @Bean
    public EmployeeDaoImpl employeeDAO() {
    	EmployeeDaoImpl dao = new EmployeeDaoImpl();
    

        return dao;
    }
}