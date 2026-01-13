package com.example.citytrafficvisualizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

class EmergencyPriorityQueue {
    static class PQNode implements Comparable<PQNode> {
        String vehicleId;
        int priority;
        String type;

        PQNode(String id, int priority, String type) {
            this.vehicleId = id;
            this.priority = priority;
            this.type = type;
        }

        @Override
        public int compareTo(PQNode other) {
            return Integer.compare(this.priority, other.priority);
        }
    }

    private final PriorityQueue<PQNode> pq = new PriorityQueue<>();

    public void enqueue(String id, int priority, String type) {
        pq.offer(new PQNode(id, priority, type));
    }

    // Now utilized in "Resolve Emergency"
    public PQNode dequeue() { return pq.poll(); }

    // Now utilized
    public boolean isEmpty() { return pq.isEmpty(); }

    public List<PQNode> getAll() {
        List<PQNode> list = new ArrayList<>(pq);
        Collections.sort(list);
        return list;
    }
}