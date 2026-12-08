package fr.epita.tests.services;


import fr.epita.quiz.datamodel.Question;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

/**
 * Plain JPA, without the DAO: the EntityManager equivalent of HibernateTest (quiz-core).
 * Here we handle the EntityManager and the transaction by hand.
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfiguration.class)
public class EntityManagerTest {

    @Autowired
    EntityManagerFactory entityManagerFactory;


    @Test
    public void test() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();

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

        entityManager.close();
    }

    @Test
    public void testDirtyChecking() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();

        EntityTransaction tx = entityManager.getTransaction();
        tx.begin();
        Question question = new Question("before");
        entityManager.persist(question);
        tx.commit();

        // the entity is still managed: changing a field is enough, no "update" call
        tx.begin();
        question.setTitle("after");
        tx.commit();
        entityManager.close();

        // new EntityManager = empty persistence context, so the value comes from the database
        EntityManager other = entityManagerFactory.createEntityManager();
        Assertions.assertEquals("after", other.find(Question.class, question.getId()).getTitle());
        other.close();
    }

    @AfterEach
    public void tearDown() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        entityManager.createQuery("DELETE FROM Question").executeUpdate();
        entityManager.getTransaction().commit();
        entityManager.close();
    }

}
