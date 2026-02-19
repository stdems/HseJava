package com.homework.task5;
import com.homework.task4.*;

public class CsvArraySerializer implements ArraySerializer {
    @Override
    public String serialize(DynamicArray array) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(array.get(i));
        }
        return sb.toString();
    }

    @Override
    public DynamicArray deserialize(String data) {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        String s = data.trim();
        if (s.isEmpty()) return arr;

        String[] parts = s.split(",");
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) arr.add(Integer.parseInt(t));
        }
        return arr;
    }
}