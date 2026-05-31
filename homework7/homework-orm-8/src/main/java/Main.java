import model.Student;
import orm.repository.DBConfig;
import orm.repository.EntityManager;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        Connection connection = DBConfig.getConnection();
        EntityManager entityManager = new EntityManager(connection);

        entityManager.createTable(Student.class);

        Student firstStudent = new Student("Иван", 20, 4.5, LocalDate.of(2022, 9, 1));
        Student secondStudent = new Student("Мария", 19, 5.0, LocalDate.of(2023, 9, 1));
        Student thirdStudent = new Student("Алексей", 21, 3.8, LocalDate.of(2024, 9, 1));

        entityManager.save(firstStudent);
        entityManager.save(secondStudent);
        entityManager.save(thirdStudent);

        System.out.println("--- findById для id=1 ---");
        Optional<Student> foundStudent = entityManager.findById(Student.class, 1L);
        System.out.println(foundStudent);

        System.out.println("\n--- findAll ---");
        List<Student> allStudents = entityManager.findAll(Student.class);
        for (Student student : allStudents) {
            System.out.println(student);
        }

        System.out.println("\n--- findById для id=999 ---");
        Optional<Student> missingStudent = entityManager.findById(Student.class, 999L);
        System.out.println(missingStudent);
    }
}
