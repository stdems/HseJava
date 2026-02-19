package com.homework.task5;
import com.homework.task4.*;

import java.nio.ByteBuffer;
import java.util.Base64;

public class BinaryArraySerializer implements ArraySerializer {
    @Override
    public String serialize(DynamicArray array) {
        int n = array.size();
        ByteBuffer buf = ByteBuffer.allocate(4 + 4 * n);
        buf.putInt(n);
        for (int i = 0; i < n; i++) {
            buf.putInt(array.get(i));
        }
        return Base64.getEncoder().encodeToString(buf.array());
    }

    @Override
    public DynamicArray deserialize(String data) {
        DynamicArray arr = new DynamicIntArray(new DoublingStrategy());
        String s = data.trim();
        if (s.isEmpty()) {
            return arr;
        }

        byte[] bytes = Base64.getDecoder().decode(s);
        ByteBuffer buf = ByteBuffer.wrap(bytes);

        if (buf.remaining() < 4) {
            return arr;
        }
        int n = buf.getInt();
        for (int i = 0; i < n && buf.remaining() >= 4; i++) {
            arr.add(buf.getInt());
        }
        return arr;
    }
}