import config.Config;
import config.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {

    @Test
    void validConfigPasses() {
        assertDoesNotThrow(() -> Validator.validate(new Config()));
    }

    @Test
    void zeroWidthThrows() {
        Config c = new Config();
        c.setWidth(0);
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void negativeWidthThrows() {
        Config c = new Config();
        c.setWidth(-1);
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void zeroHeightThrows() {
        Config c = new Config();
        c.setHeight(0);
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void zeroThreadsThrows() {
        Config c = new Config();
        c.setThreads(0);
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void zeroIterationCountThrows() {
        Config c = new Config();
        c.setIterationCount(0);
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void symmetryLevelZeroThrows() {
        Config c = new Config();
        c.setSymmetryLevel(0);
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void unknownFunctionThrows() {
        Config c = new Config();
        c.setFunctions(List.<String[]>of(new String[]{"unknown", "1.0"}));
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void zeroFunctionWeightThrows() {
        Config c = new Config();
        c.setFunctions(List.<String[]>of(new String[]{"swirl", "0.0"}));
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void negativeFunctionWeightThrows() {
        Config c = new Config();
        c.setFunctions(List.<String[]>of(new String[]{"heart", "-1.0"}));
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void affineParamsWrongLengthThrows() {
        Config c = new Config();
        c.setAffineParams(List.of(new double[]{1.0, 2.0, 3.0}));
        assertThrows(IllegalArgumentException.class, () -> Validator.validate(c));
    }

    @Test
    void validFunctionsPass() {
        Config c = new Config();
        c.setFunctions(List.<String[]>of(
                new String[]{"sinusoidal", "1.0"},
                new String[]{"spherical", "0.5"},
                new String[]{"swirl", "2.0"},
                new String[]{"horseshoe", "1.0"},
                new String[]{"heart", "0.1"}
        ));
        assertDoesNotThrow(() -> Validator.validate(c));
    }

    @Test
    void validAffineParamsPasses() {
        Config c = new Config();
        c.setAffineParams(List.of(new double[]{1.0, 0.0, 0.0, 0.0, 1.0, 0.0}));
        assertDoesNotThrow(() -> Validator.validate(c));
    }
}
