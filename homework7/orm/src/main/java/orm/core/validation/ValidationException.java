package orm.core.validation;

import orm.core.OrmException;

import java.util.List;

public class ValidationException extends OrmException {

    private final List<Violation> violations;

    public ValidationException(List<Violation> violations) {
        super("Валидация не прошла, нарушений: " + violations.size());
        this.violations = violations;
    }

    public List<Violation> getViolations() {
        return violations;
    }
}
