package fr.epita.tests.services;


import fr.epita.quiz.datamodel.Question;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

/**
 * The persistence unit without Spring: plain JPA, transactions handled by hand.
 * This is the work that @Transactional does for us in QuestionJPADAOTest and QuestionServiceTest.
 */
public class PersistenceUnitTest {

    static EntityManagerFactory entityManagerFactory;

    @BeforeAll
    public static void setUpAll() {
        // same persistence unit as Spring, but another in-memory database (properties can be overridden)
        entityManagerFactory = Persistence.createEntityManagerFactory("quiz",
                Map.of("jakarta.persistence.jdbc.url", "jdbc:h2:mem:quiz-pu-standalone;DB_CLOSE_DELAY=-1"));
    }

    @AfterAll
    public static void tearDownAll() {
        entityManagerFactory.close();
    }


    @Test
    public void testCommit() {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            EntityTransaction tx = entityManager.getTransaction();
            tx.begin();
            entityManager.persist(new Question("test"));
            tx.commit();

            List<Question> questionList = entityManager
                    .createQuery("SELECT q FROM Question q WHERE q.title = :title", Question.class)
                    .setParameter("title", "test")
                    .getResultList();
            System.out.println(questionList);
            Assertions.assertEquals(1, questionList.size());
        }
    }

    @Test
    public void testRollback() {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            EntityTransaction tx = entityManager.getTransaction();
            tx.begin();
            entityManager.persist(new Question("never saved"));
            // what @Transactional does when the method throws a RuntimeException
            tx.rollback();
        }

        Assertions.assertEquals(0L, countQuestions());
    }

    @AfterEach
    public void tearDown() {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            entityManager.getTransaction().begin();
            entityManager.createQuery("DELETE FROM Question").executeUpdate();
            entityManager.getTransaction().commit();
        }
    }

    private long countQuestions() {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            return entityManager.createQuery("SELECT count(q) FROM Question q", Long.class).getSingleResult();
        }
    }

}
