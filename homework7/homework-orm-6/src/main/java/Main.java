import model.Student;
import orm.repository.DBConfig;
import orm.repository.EntityManager;

import java.sql.Connection;

public class Main {

    public static void main(String[] args) {
        Connection connection = DBConfig.getConnection();
        EntityManager entityManager = new EntityManager(connection);

        entityManager.createTable(Student.class);

        Student firstStudent = new Student("Иван", 20, 4.5);
        Student secondStudent = new Student("Мария", 19, 5.0);
        Student thirdStudent = new Student("Алексей", 21, 3.8);

        Long firstId = entityManager.save(firstStudent);
        Long secondId = entityManager.save(secondStudent);
        Long thirdId = entityManager.save(thirdStudent);

        System.out.println("Сохранён студент с id: " + firstId);
        System.out.println("Сохранён студент с id: " + secondId);
        System.out.println("Сохранён студент с id: " + thirdId);
    }
}
