import com.homework.task5.*;
import com.homework.task4.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest5 {
    @Test
    void testFactoryCsv() {
        ArraySerializer s = SerializerFactory.forFormat("array.csv");
        assertInstanceOf(CsvArraySerializer.class, s);
    }

    @Test
    void testFactoryJson() {
        ArraySerializer s = SerializerFactory.forFormat("array.json");
        assertInstanceOf(JsonArraySerializer.class, s);
    }

    @Test
    void testFactoryXml() {
        ArraySerializer s = SerializerFactory.forFormat("array.xml");
        assertInstanceOf(XmlArraySerializer.class, s);
    }

    @Test
    void testFactoryBin() {
        ArraySerializer s = SerializerFactory.forFormat("array.bin");
        assertInstanceOf(BinaryArraySerializer.class, s);
    }

    @Test
    void testCsvSerDes() {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        arr.add(1);
        arr.add(2);
        arr.add(3);
        ArraySerializer s = new CsvArraySerializer();
        String data = s.serialize(arr);
        DynamicArray restored = s.deserialize(data);

        assertEquals(arr.size(), restored.size());
        for (int i = 0; i < arr.size(); i++) {
            assertEquals(arr.get(i), restored.get(i));
        }
    }

    @Test
    void testJsonSerDes() {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        arr.add(10);
        arr.add(-5);
        arr.add(7);
        ArraySerializer s = new JsonArraySerializer();
        String data = s.serialize(arr);
        DynamicArray restored = s.deserialize(data);

        assertEquals(arr.size(), restored.size());
        for (int i = 0; i < arr.size(); i++) {
            assertEquals(arr.get(i), restored.get(i));
        }
    }

    @Test
    void testXmlSerDes() {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        arr.add(4);
        arr.add(0);
        arr.add(9);
        ArraySerializer s = new XmlArraySerializer();
        String data = s.serialize(arr);
        DynamicArray restored = s.deserialize(data);

        assertEquals(arr.size(), restored.size());
        for (int i = 0; i < arr.size(); i++) {
            assertEquals(arr.get(i), restored.get(i));
        }
    }

    @Test
    void testBinarySerDes() {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        arr.add(100);
        arr.add(200);
        arr.add(300);
        ArraySerializer s = new BinaryArraySerializer();
        String data = s.serialize(arr);
        DynamicArray restored = s.deserialize(data);

        assertEquals(arr.size(), restored.size());
        for (int i = 0; i < arr.size(); i++) {
            assertEquals(arr.get(i), restored.get(i));
        }
    }
}