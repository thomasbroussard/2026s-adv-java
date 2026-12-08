package fr.epita.quiz.services.impl;

import fr.epita.quiz.datamodel.Question;
import fr.epita.quiz.services.api.IQuestionDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of the Question DAO, based on the EntityManager.
 * <p>
 * Compared to QuestionJDBCDAO (quiz-core module):
 * <ul>
 *     <li>no SQL: the mapping comes from the annotations on {@link Question}</li>
 *     <li>no table creation: Hibernate generates the schema (hibernate.hbm2ddl.auto)</li>
 *     <li>no connection handling: Spring injects a shared, transaction-scoped EntityManager
 *     and opens / commits / rolls back the transaction around each {@code @Transactional} method</li>
 * </ul>
 */
@Transactional
public class QuestionJPADAO implements IQuestionDAO {

    /**
     * Not a real EntityManager: a Spring proxy that delegates to the EntityManager
     * bound to the current transaction. Thread-safe, so it can live in a singleton bean.
     */
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Makes a new Question managed: its id is generated, the INSERT is sent at commit time.
     */
    @Override
    public Question create(Question question) {
        entityManager.persist(question);
        return question;
    }

    /**
     * Finds a Question by primary key.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Question> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Question.class, id));
    }

    /**
     * Retrieves all questions with a JPQL query (entity and attribute names, not table and columns).
     */
    @Override
    @Transactional(readOnly = true)
    public List<Question> findAll() {
        return entityManager.createQuery("SELECT q FROM Question q ORDER BY q.id", Question.class)
                .getResultList();
    }

    /**
     * Copies the state of a detached Question onto the managed one: the UPDATE is sent at commit time.
     * Returns false when no Question has this id (merge would otherwise insert a new row).
     */
    @Override
    public boolean update(Question question) {
        if (question.getId() == null || entityManager.find(Question.class, question.getId()) == null) {
            return false;
        }
        entityManager.merge(question);
        return true;
    }

    /**
     * Deletes a Question by primary key: the entity must be managed before being removed.
     */
    @Override
    public boolean deleteById(Long id) {
        Question question = entityManager.find(Question.class, id);
        if (question == null) {
            return false;
        }
        entityManager.remove(question);
        return true;
    }
}
