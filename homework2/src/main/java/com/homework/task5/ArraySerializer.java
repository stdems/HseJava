package com.homework.task5;
import com.homework.task4.DynamicArray;

public interface ArraySerializer {
    String serialize(DynamicArray array);
    DynamicArray deserialize(String data);
}