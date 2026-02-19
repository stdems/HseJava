package com.homework.task4;

import java.util.Arrays;

public class DynamicIntArray implements DynamicArray {
    private int[] data;
    private int size;
    private final CapacityStrategy strategy;

    public DynamicIntArray(CapacityStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException();
        }
        this.strategy = strategy;
        data = new int[10];
        size = 0;
    }

    private void ensureCapacity(int requiredSize) {
        if (requiredSize <= data.length) {
            return;
        }
        int newCapacity = strategy.calculateNewCapacity(data.length, requiredSize);
        if (newCapacity < requiredSize) {
            newCapacity = requiredSize;
        }
        data = Arrays.copyOf(data, newCapacity);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(int element) {
        return indexOf(element) != -1;
    }

    @Override
    public boolean add(int e) {
        ensureCapacity(size + 1);
        data[size] = e;
        size++;
        return true;
    }

    @Override
    public boolean containsAll(DynamicArray c) {
        for (int i = 0; i < c.size(); i++) {
            if (!contains(c.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(DynamicArray c) {
        if (c.isEmpty()) return false;
        ensureCapacity(size + c.size());
        for (int i = 0; i < c.size(); i++) {
            data[size] = c.get(i);
            ++size;
        }
        return true;
    }

    @Override
    public boolean addAll(int index, DynamicArray c) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException();
        }
        if (c.isEmpty()) return false;
        ensureCapacity(size + c.size());

        for (int i = size - 1; i >= index; i--) {
            data[i + c.size()] = data[i];
        }
        for (int i = 0; i < c.size(); i++) {
            data[index + i] = c.get(i);
        }
        size += c.size();
        return true;
    }

    @Override
    public boolean removeAll(DynamicArray c) {
        boolean change = false;
        int nsize = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(data[i])) {
                data[nsize] = data[i];
                ++nsize;
            } else {
                change = true;
            }
        }
        size = nsize;
        return change;
    }

    @Override
    public boolean retainAll(DynamicArray c) {
        boolean change = false;
        int nsize = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(data[i])) {
                data[nsize] = data[i];
                ++nsize;
            } else {
                change = true;
            }
        }
        size = nsize;
        return change;
    }

    @Override
    public void sort() {
        Arrays.sort(data, 0, size);
    }

    @Override
    public void clear() {
        size = 0;
    }

    @Override
    public int get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        return data[index];
    }

    @Override
    public int set(int index, int element) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        int old = data[index];
        data[index] = element;
        return old;
    }

    @Override
    public void add(int index, int element) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException();
        ensureCapacity(size + 1);
        for (int i = size - 1; i >= index; i--) {
            data[i + 1] = data[i];
        }
        data[index] = element;
        ++size;
    }

    @Override
    public int remove(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        int removed = data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        --size;
        return removed;
    }

    @Override
    public int indexOf(int element) {
        for (int i = 0; i < size; i++) {
            if (data[i] == element) return i;
        }
        return -1;
    }

    @Override
    public int lastIndexOf(int element) {
        for (int i = size - 1; i >= 0; i--) {
            if (data[i] == element) return i;
        }
        return -1;
    }
}