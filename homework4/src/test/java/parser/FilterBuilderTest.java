package parser;

import model.Launch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FilterBuilderTest {
    private FilterBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new FilterBuilder();
    }

    @Test
    void buildSuccessFilterReturnsValidJson() {
        String result = builder.buildSuccessFilter(true);
        assertTrue(result.contains("true"));
    }

    @Test
    void buildDateFilterContainsDates() {
        String result = builder.buildDateFilter("2020-01-01", "2020-12-31");
        assertTrue(result.contains("2020-01-01"));
        assertTrue(result.contains("2020-12-31"));
    }

    @Test
    void toJsonSerializesLaunchCorrectly() {
        Launch launch = new Launch("id1", "FalconSat", 1, "2006-03-24T22:30:00.000Z",
                false, false, "details", List.of(), List.of());
        String json = builder.toJson(launch);
        assertTrue(json.contains("FalconSat"));
    }

    @Test
    void toJsonHandlesNullFields() {
        Launch launch = new Launch(null, null, 0, null, null, false, null, null, null);
        assertDoesNotThrow(() -> builder.toJson(launch));
    }
}
