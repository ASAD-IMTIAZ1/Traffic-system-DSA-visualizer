package com.example.citytrafficvisualizer;

class VehicleNode {
    String vehicleId;
    String location;
    double speed;
    VehicleNode next;
    VehicleNode prev;

    VehicleNode(String id, String loc, double speed) {
        this.vehicleId = id;
        this.location = loc;
        this.speed = speed;
    }
}