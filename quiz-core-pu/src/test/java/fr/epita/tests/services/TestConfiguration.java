package fr.epita.tests.services;

import fr.epita.quiz.services.QuestionService;
import fr.epita.quiz.services.api.IQuestionDAO;
import fr.epita.quiz.services.impl.QuestionJPADAO;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement // makes @Transactional work (proxies around the DAO and the service)
public class TestConfiguration {

    /**
     * Builds the EntityManagerFactory from the "quiz" persistence unit (META-INF/persistence.xml):
     * entities, connection and schema generation come from that file, not from Spring.
     * No DataSource bean, no hibernate Properties bean.
     */
    @Bean
    public LocalEntityManagerFactoryBean entityManagerFactory() {
        LocalEntityManagerFactoryBean emf = new LocalEntityManagerFactoryBean();
        emf.setPersistenceUnitName("quiz");
        return emf;
    }

    /**
     * Opens, commits or rolls back the JPA transactions declared with @Transactional.
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    public IQuestionDAO questionJPADAO() {
        // the EntityManager is injected by Spring in the @PersistenceContext field
        return new QuestionJPADAO();
    }

    @Bean
    public QuestionService questionService(IQuestionDAO questionDAO) {
        return new QuestionService(questionDAO);
    }

}
