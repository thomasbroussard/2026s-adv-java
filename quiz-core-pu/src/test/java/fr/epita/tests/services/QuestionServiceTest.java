package fr.epita.tests.services;

import fr.epita.quiz.datamodel.Question;
import fr.epita.quiz.services.QuestionService;
import fr.epita.quiz.services.api.IQuestionDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.sql.SQLException;
import java.util.List;

/**
 * No @Transactional on this test class: the transactions of the service are really committed
 * (or rolled back), and the checks are made with a new EntityManager, outside of them.
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfiguration.class)
public class QuestionServiceTest {

    @Autowired
    QuestionService questionService;

    @Autowired
    IQuestionDAO questionDAO;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    @DisplayName("AT010-When Creating several valid Questions, they should all be committed")
    public void testCreateAll() throws SQLException {
        //when
        questionService.createAll(List.of(new Question("q1"), new Question("q2"), new Question("q3")));

        //then
        Assertions.assertEquals(List.of("q1", "q2", "q3"), titlesInDatabase());
    }

    @Test
    @DisplayName("AT011-When one Question is invalid, none should be committed (rollback)")
    public void testCreateAllRollback() {
        //given: the third one is invalid, the two first ones are created before the exception
        List<Question> questions = List.of(new Question("q1"), new Question("q2"), new Question(" "));

        //when
        Assertions.assertThrows(IllegalArgumentException.class, () -> questionService.createAll(questions));

        //then
        Assertions.assertEquals(List.of(), titlesInDatabase());
    }

    @Test
    @DisplayName("AT012-Without a service transaction, each DAO call commits on its own")
    public void testWithoutServiceTransaction() throws SQLException {
        //when: the two first creations of AT011, with direct DAO calls (one transaction per call)
        questionDAO.create(new Question("q1"));
        questionDAO.create(new Question("q2"));

        //then: already committed, so an error on a third question could not undo them anymore
        Assertions.assertEquals(List.of("q1", "q2"), titlesInDatabase());
    }

    @Test
    @DisplayName("AT013-When Renaming a Question, the change of the managed entity should be committed")
    public void testRename() throws SQLException {
        //given
        Long id = questionDAO.create(new Question("before")).getId();

        //when
        boolean renamed = questionService.rename(id, "after");

        //then
        Assertions.assertTrue(renamed);
        Assertions.assertEquals(List.of("after"), titlesInDatabase());
        Assertions.assertFalse(questionService.rename(-1L, "ghost"));
    }

    @AfterEach
    public void tearDown() {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            entityManager.getTransaction().begin();
            entityManager.createQuery("DELETE FROM Question").executeUpdate();
            entityManager.getTransaction().commit();
        }
    }

    /** Reads the database with a new EntityManager, outside of any service transaction. */
    private List<String> titlesInDatabase() {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            return entityManager.createQuery("SELECT q.title FROM Question q ORDER BY q.id", String.class)
                    .getResultList();
        }
    }

}
