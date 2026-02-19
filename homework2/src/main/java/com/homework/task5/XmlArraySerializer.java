package com.homework.task5;
import com.homework.task4.*;

public class XmlArraySerializer implements ArraySerializer {
    @Override
    public String serialize(DynamicArray array) {
        StringBuilder sb = new StringBuilder();
        sb.append("<array>");
        for (int i = 0; i < array.size(); i++) {
            sb.append("<value>").append(array.get(i)).append("</value>");
        }
        sb.append("</array>");
        return sb.toString();
    }

    @Override
    public DynamicArray deserialize(String data) {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        String s = data.trim();

        int pos = 0;
        while (true) {
            int a = s.indexOf("<value>", pos);
            if (a < 0) break;
            int b = s.indexOf("</value>", a);
            if (b < 0) break;

            String num = s.substring(a + 7, b).trim();
            if (!num.isEmpty()) {
                arr.add(Integer.parseInt(num));
            }
            pos = b + 8;
        }
        return arr;
    }
}