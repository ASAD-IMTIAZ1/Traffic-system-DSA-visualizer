package com.example.citytrafficvisualizer;

import java.util.ArrayList;
import java.util.List;

class SLLNode {
    String value;
    SLLNode next;
    SLLNode(String val) { this.value = val; this.next = null; }
}

class SinglyLinkedList {
    private SLLNode head;
    private int size = 0;

    public void add(String value) {
        SLLNode node = new SLLNode(value);
        if (head == null) {
            head = node;
        } else {
            SLLNode cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = node;
        }
        size++;
    }

    public boolean remove(String value) {
        if (head == null) return false;
        if (head.value.equals(value)) {
            head = head.next;
            size--;
            return true;
        }
        SLLNode prev = head;
        SLLNode cur = head.next;
        while (cur != null) {
            if (cur.value.equals(value)) {
                prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public List<String> toList() {
        List<String> out = new ArrayList<>();
        SLLNode cur = head;
        while (cur != null) {
            out.add(cur.value);
            cur = cur.next;
        }
        return out;
    }

    // Now utilized in stats
    public int size() {
        return size;
    }
}

