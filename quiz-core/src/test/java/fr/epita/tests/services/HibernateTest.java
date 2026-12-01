package fr.epita.tests.services;


import fr.epita.quiz.datamodel.Question;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes=TestConfiguration.class)
public class HibernateTest {

    @Autowired
    SessionFactory sessionFactory;


    @Test
    public void test() {
        Session session = sessionFactory.openSession();

        Transaction tx = session.beginTransaction();
        session.persist(new Question("test"));


        tx.commit();

        List<Question> questionList = session.createQuery("from Question q where q.title = 'test' ", Question.class).list();
        System.out.println(questionList);

        session.close();
    }



}
