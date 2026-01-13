package com.example.citytrafficvisualizer;


import java.util.ArrayList;
import java.util.List;

class DoublyLinkedList {
    VehicleNode head, tail;
    int size = 0;

    //maintained a tail only
    public void addVehicle(String id, String loc, double speed) {
        VehicleNode newNode = new VehicleNode(id, loc, speed);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
    }

    public void removeVehicle(String id) {
        VehicleNode curr = head;
        while (curr != null) {
            if (curr.vehicleId.equals(id)) {
                if (curr == head)
                    head = curr.next;
                if (curr == tail)
                    tail = curr.prev;
                if (curr.prev != null)
                    curr.prev.next = curr.next;
                if (curr.next != null)
                    curr.next.prev = curr.prev;
                size--;
                return;
            }
            curr = curr.next;
        }
    }

    public List<VehicleNode> getAllVehicles() {
        List<VehicleNode> list = new ArrayList<>();
        VehicleNode curr = head;
        while (curr != null) {
            list.add(curr);
            curr = curr.next;
        }
        return list;
    }

    // Helper to utilize 'prev' pointer logic
    public List<VehicleNode> getAllVehiclesReverse() {
        List<VehicleNode> list = new ArrayList<>();
        VehicleNode curr = tail;
        while (curr != null) {
            list.add(curr);
            curr = curr.prev;
        }
        return list;
    }


    public boolean updateVehicleStatus(String id, String newLoc, Double newSpeed) {
        VehicleNode curr = head;
        while (curr != null) {
            if (curr.vehicleId.equals(id)) {

                if (newLoc != null && !newLoc.isEmpty()) curr.location = newLoc;
                if (newSpeed != null) curr.speed = newSpeed;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }
}
