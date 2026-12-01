package fr.epita.tests.services;

import fr.epita.quiz.services.api.IQuestionDAO;
import fr.epita.quiz.services.impl.QuestionJDBCDAO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean;

import javax.sql.DataSource;
import javax.xml.crypto.Data;
import java.sql.SQLException;
import java.util.Properties;

@Configuration
public class TestConfiguration {


    @Bean
    public IQuestionDAO questionJDBCDAO(DataSource ds) throws SQLException {
        return new QuestionJDBCDAO(ds);
    }

    @Bean(name = "testString")
    public String dummyQuestionTitle() {
        return "testquestion?" ;
    }

    @Bean(name = "testString2")
    public String dummyQuestionTitle2() {
        return "testquestion?" ;
    }

    @Bean
    public DataSource mainDataSource() {
        return new DriverManagerDataSource("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Bean(name = "hibernateProperties")
    public Properties hibernateProperties() {
        Properties properties = new Properties();
        properties.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        properties.put("hibernate.hbm2ddl.auto", "create");
        properties.put("hibernate.show_sql", "true");
        return properties;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource, @Qualifier("hibernateProperties") Properties hibernateProperties) {
        LocalSessionFactoryBean sessionFactory = new LocalSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setPackagesToScan("fr.epita.quiz.datamodel");
        sessionFactory.setHibernateProperties(hibernateProperties);
        return sessionFactory;
    }

}
