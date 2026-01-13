package com.example.citytrafficvisualizer;

import java.util.List;

class TrafficSignalBST {
    static class SignalNode {
        int signalId;
        String location;
        String status;
        int timer;
        SignalNode left, right;

        SignalNode(int id, String loc, String status, int timer) {
            this.signalId = id;
            this.location = loc;
            this.status = status;
            this.timer = timer;
        }
    }

    SignalNode root;

    public void insert(int id, String loc, String status, int timer) {
        root = insertRec(root, id, loc, status, timer);
    }

    private SignalNode insertRec(SignalNode node, int id, String loc, String status, int timer) {
        if (node == null)
            return new SignalNode(id, loc, status, timer);
        if (id < node.signalId)
            node.left = insertRec(node.left, id, loc, status, timer);
        else if (id > node.signalId)
            node.right = insertRec(node.right, id, loc, status, timer);
        return node;
    }

    public SignalNode search(int id) {
        return searchRec(root, id);
    }

    private SignalNode searchRec(SignalNode node, int id) {
        if (node == null || node.signalId == id) return node;
        if (id < node.signalId) return searchRec(node.left, id);
        return searchRec(node.right, id);
    }

    public void inorder(SignalNode node, List<SignalNode> list) {
        if (node != null) {
            inorder(node.left, list);
            list.add(node);
            inorder(node.right, list);
        }
    }

    public void delete(int id) {
        root = deleteRec(root, id);
    }

    private SignalNode deleteRec(SignalNode root, int id) {
        if (root == null) return root;

        if (id < root.signalId)
            root.left = deleteRec(root.left, id);
        else if (id > root.signalId)
            root.right = deleteRec(root.right, id);
        else {
            if (root.left == null)
                return root.right;
            if (root.right == null)
                return root.left;
            root.signalId = minValue(root.right);
            root.right = deleteRec(root.right, root.signalId);
        }
        return root;
    }

    private int minValue(SignalNode root) {
        int minv = root.signalId;
        while (root.left != null) {
            minv = root.left.signalId;
            root = root.left;
        }
        return minv;
    }
}