import com.homework.task2.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest2 {
    @Test
    void testAddAndGet() {
        DynamicArray arr = new DynamicIntArray();
        arr.add(10);
        arr.add(20);
        arr.add(30);

        assertEquals(3, arr.size());
        assertEquals(10, arr.get(0));
        assertEquals(20, arr.get(1));
        assertEquals(30, arr.get(2));
//        for (int i = 0; i < arr.size(); i++) {
//            System.out.println(arr.get(i));
//        }
    }

    @Test
    void testAddByIndex() {
        DynamicArray arr = new DynamicIntArray();
        arr.add(1);
        arr.add(3);
        arr.add(1, 2);

        assertEquals(3, arr.size());
        assertEquals(2, arr.get(1));
//        System.out.println(arr.size());
    }

    @Test
    void testRemove() {
        DynamicArray arr = new DynamicIntArray();

        arr.add(5);
        arr.add(6);
        arr.add(7);
        int removed = arr.remove(1);

        assertEquals(6, removed);
        assertEquals(2, arr.size());
        assertEquals(7, arr.get(1));
//        System.out.println(removed);
    }

    @Test
    void testContains() {
        DynamicArray arr = new DynamicIntArray();
        arr.add(100);
        assertTrue(arr.contains(100));
        assertFalse(arr.contains(200));
    }

    @Test
    void testSort() {
        DynamicArray arr = new DynamicIntArray();
        arr.add(3);
        arr.add(1);
        arr.add(2);
        arr.sort();

        assertEquals(1, arr.get(0));
        assertEquals(2, arr.get(1));
        assertEquals(3, arr.get(2));
    }
}