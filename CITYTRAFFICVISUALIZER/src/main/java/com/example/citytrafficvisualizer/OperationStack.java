package com.example.citytrafficvisualizer;

import java.util.ArrayList;

class OperationStack<T> {
    private final ArrayList<T> items = new ArrayList<>();

    public void push(T item)
    {
        items.add(item);
    }
    public T pop() {
        return items.isEmpty() ? null : items.remove(items.size() - 1);
    }

    public T peek() {
        return items.isEmpty() ? null : items.get(items.size() - 1);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
