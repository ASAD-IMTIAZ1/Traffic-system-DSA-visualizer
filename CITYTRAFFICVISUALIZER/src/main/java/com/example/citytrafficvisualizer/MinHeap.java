
package com.example.citytrafficvisualizer;

import java.util.ArrayList;
import java.util.List;

class MinHeap {
    //list allows us to calculate parent and child relationships using math rather than pointers.
    private final List<Integer> heap = new ArrayList<>();

    public void insert(int val) {
        heap.add(val); //add value
        siftUp(heap.size() - 1);
    }

    public Integer extractMin() {
        if (heap.isEmpty())
            return null;
        int min = heap.get(0); //top
        int last = heap.remove(heap.size() - 1); //bottom - newest element
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return min;
    }

    public List<Integer> toList() {
        return new ArrayList<>(heap);
    }
//
//    public boolean isEmpty() { return heap.isEmpty(); }

    private void siftUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (heap.get(parent) <= heap.get(idx)) break;
            swap(parent, idx);
            idx = parent;
        }
    }

    private void siftDown(int idx) {
        int n = heap.size();
        while (true) {
            int left = 2 * idx + 1,
                    right = 2 * idx + 2,
                    smallest = idx;
            if (left < n && heap.get(left) < heap.get(smallest))
                smallest = left;
            if (right < n && heap.get(right) < heap.get(smallest))
                smallest = right;
            if (smallest == idx)
                break;
            swap(idx, smallest);
            idx = smallest;
        }
    }

    private void swap(int i, int j) {
        int t = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, t);
    }
}
