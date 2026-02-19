package com.homework.task5;
import com.homework.task4.*;

public class JsonArraySerializer implements ArraySerializer {
    @Override
    public String serialize(DynamicArray array) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"elements\":[");
        for (int i = 0; i < array.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(array.get(i));
        }
        sb.append("]}");
        return sb.toString();
    }

    @Override
    public DynamicArray deserialize(String data) {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        String s = data.trim();

        int l = s.indexOf('[');
        int r = s.indexOf(']');
        if (l < 0 || r < 0 || r <= l) {
            return arr;
        }

        String inside = s.substring(l + 1, r).trim();
        if (inside.isEmpty()) {
            return arr;
        }

        String[] parts = inside.split(",");
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) arr.add(Integer.parseInt(t));
        }
        return arr;
    }
}