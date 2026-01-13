package com.example.citytrafficvisualizer;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

class TrafficQueue<T> {
    private final LinkedList<T> items = new LinkedList<>();

    public void enqueue(T item) {
        items.addLast(item); }
    public T dequeue() {
        return items.isEmpty() ? null : items.removeFirst();
    }

    public T front() {
        return items.isEmpty() ? null : items.getFirst();
    }

    public boolean isEmpty() {
        return items.isEmpty(); }

    public int size() {
        return items.size();
    }
//return dummy arraylist to ensure that the queue remains intact while we delete the front of the queue

    public List<T> getAll() {
        return new ArrayList<>(items);
    }
}