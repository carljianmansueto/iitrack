package com.iitrack.structures;

import java.util.Arrays;
import java.util.NoSuchElementException;

/** A simple growable stack (last in, first out) built on an array. Used for screen history. */
public class ArrayStack<T> {
    private Object[] data = new Object[8];
    private int size;

    public void push(T value) {
        if (size == data.length) data = Arrays.copyOf(data, size * 2);
        data[size++] = value;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (size == 0) throw new NoSuchElementException("stack is empty");
        T value = (T) data[--size];
        data[size] = null;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (size == 0) throw new NoSuchElementException("stack is empty");
        return (T) data[size - 1];
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }

    public void clear() {
        Arrays.fill(data, 0, size, null);
        size = 0;
    }
}
