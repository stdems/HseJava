import com.homework.task4.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest4 {
    @Test
    void testDoublingStrategy() {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        for (int i = 0; i < 50; i++) {
            arr.add(i);
        }
        assertEquals(50, arr.size());
        assertEquals(0, arr.get(0));
        assertEquals(49, arr.get(49));
    }

    @Test
    void testFixedIncrementStrategy() {
        DynamicArray arr = new DynamicIntArray(new FixedIncrementStrategy(5));
        for (int i = 0; i < 30; i++) {
            arr.add(i);
        }
        assertEquals(30, arr.size());
        assertTrue(arr.contains(10));
        assertFalse(arr.contains(100));
    }

    @Test
    void testGoldenRatioStrategy() {
        DynamicArray arr = new DynamicIntArray(new GoldenRatioStrategy());
        for (int i = 0; i < 40; i++) {
            arr.add(i);
        }
        assertEquals(40, arr.size());
        assertEquals(20, arr.get(20));
    }

    @Test
    void testAddRemoveWithStrategy() {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        arr.add(1);
        arr.add(2);
        arr.add(3);
        int removed = arr.remove(1);
        assertEquals(2, removed);
        assertEquals(2, arr.size());
        assertEquals(3, arr.get(1));
    }
}