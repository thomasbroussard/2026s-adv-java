package fr.epita.quiz.services;

import fr.epita.quiz.datamodel.Question;
import fr.epita.quiz.services.api.IQuestionDAO;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Business layer: one method = one transaction, whatever the number of DAO calls inside.
 * <p>
 * Rollback rules of {@code @Transactional}:
 * <ul>
 *     <li>RuntimeException (and Error): rollback, by default</li>
 *     <li>checked exception: COMMIT by default, hence {@code rollbackFor = SQLException.class},
 *     because the IQuestionDAO methods declare SQLException</li>
 * </ul>
 * {@code @Transactional} only works through the Spring proxy: the service must be a Spring bean
 * (not created with {@code new} by the caller), and a call from one method of this class to another
 * one does not go through the proxy.
 */
@Transactional(rollbackFor = SQLException.class)
public class QuestionService {

    private final IQuestionDAO questionDAO;

    public QuestionService(IQuestionDAO questionDAO) {
        this.questionDAO = questionDAO;
    }

    /**
     * All or nothing: if one question is invalid, the questions already created
     * in this call are rolled back too.
     */
    public List<Question> createAll(List<Question> questions) throws SQLException {
        for (Question question : questions) {
            if (question.getTitle() == null || question.getTitle().isBlank()) {
                throw new IllegalArgumentException("A question needs a title");
            }
            questionDAO.create(question);
        }
        return questions;
    }

    /**
     * Inside the transaction, the Question returned by the DAO is managed:
     * changing its title is enough, the UPDATE is sent at commit time (dirty checking),
     * there is no call to update().
     */
    public boolean rename(Long id, String newTitle) throws SQLException {
        Optional<Question> question = questionDAO.findById(id);
        if (question.isEmpty()) {
            return false;
        }
        question.get().setTitle(newTitle);
        return true;
    }
}
