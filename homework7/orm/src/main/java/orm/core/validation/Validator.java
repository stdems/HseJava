package orm.core.validation;

import orm.annotation.validation.Constraint;
import orm.core.OrmException;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class Validator {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List<Violation> validate(Object entity) {
        List<Violation> violations = new ArrayList<>();
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object fieldValue;
            try {
                fieldValue = field.get(entity);
            } catch (IllegalAccessException exception) {
                throw new OrmException("Ошибка доступа к полю " + field.getName(), exception);
            }
            for (Annotation annotation : field.getDeclaredAnnotations()) {
                Constraint constraint = annotation.annotationType().getAnnotation(Constraint.class);
                if (constraint == null) {
                    continue;
                }
                try {
                    Class<?> validatorClass = constraint.validatedBy();
                    ConstraintValidator validator = (ConstraintValidator) validatorClass.getDeclaredConstructor().newInstance();
                    boolean isValid = validator.isValid(fieldValue, annotation);
                    if (!isValid) {
                        String message = (String) annotation.annotationType().getMethod("message").invoke(annotation);
                        violations.add(new Violation(field.getName(), fieldValue, message, annotation.annotationType()));
                    }
                } catch (Exception exception) {
                    throw new OrmException("Ошибка при валидации поля " + field.getName(), exception);
                }
            }
        }
        return violations;
    }
}
