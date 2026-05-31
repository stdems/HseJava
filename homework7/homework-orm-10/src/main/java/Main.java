import model.RegistrationForm;
import orm.core.validation.ValidationException;
import orm.core.validation.Violation;
import orm.repository.DBConfig;
import orm.repository.EntityManager;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Connection connection = DBConfig.getConnection();
        EntityManager entityManager = new EntityManager(connection);

        entityManager.createTable(RegistrationForm.class);

        System.out.println("--- Сохранение валидной формы ---");
        RegistrationForm validForm = new RegistrationForm("alice123", "securePass1", 22);
        entityManager.save(validForm);
        System.out.println(validForm);

        System.out.println("\n--- Попытка save невалидной формы (login=ab, password=123, age=15) ---");
        RegistrationForm invalidForm = new RegistrationForm("ab", "123", 15);
        try {
            entityManager.save(invalidForm);
        } catch (ValidationException exception) {
            System.out.println(exception.getMessage());
            for (Violation violation : exception.getViolations()) {
                System.out.println("Нарушение: поле=" + violation.field()
                        + ", значение=" + violation.invalidValue()
                        + ", сообщение=" + violation.message());
            }
        }

        System.out.println("\n--- Попытка saveAll с одной невалидной формой (login=null) ---");
        List<RegistrationForm> forms = new ArrayList<>();
        forms.add(new RegistrationForm("bob456", "password123", 25));
        forms.add(new RegistrationForm(null, "pass", 17));
        try {
            entityManager.saveAll(forms);
        } catch (ValidationException exception) {
            System.out.println("Batch отклонён полностью из-за невалидных данных");
        }

        long totalForms = entityManager.count(RegistrationForm.class);
        System.out.println("Форм в таблице: " + totalForms);
    }
}
