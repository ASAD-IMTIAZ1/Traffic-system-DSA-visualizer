package com.example.citytrafficvisualizer;

import java.util.List;

class AVLTree {
    static class AVLNode {
        int intersectionId;
        String name;
        int congestionLevel;
        int height;
        AVLNode left, right;

        AVLNode(int id, String name, int congestion) {
            this.intersectionId = id;
            this.name = name;
            this.congestionLevel = congestion;
            this.height = 1;
        }
    }

    AVLNode root;

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insert(int id, String name, int congestion) {
        root = insertRec(root, id, name, congestion);
    }

    private AVLNode insertRec(AVLNode node, int id, String name, int congestion) {
        if (node == null) return new AVLNode(id, name, congestion);
        if (id < node.intersectionId) node.left = insertRec(node.left, id, name, congestion);
        else if (id > node.intersectionId) node.right = insertRec(node.right, id, name, congestion);
        else return node;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1 && id < node.left.intersectionId) return rightRotate(node);
        if (balance < -1 && id > node.right.intersectionId) return leftRotate(node);
        if (balance > 1 && id > node.left.intersectionId) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && id < node.right.intersectionId) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public void inorder(AVLNode node, List<AVLNode> list) {
        if (node != null) {
            inorder(node.left, list);
            list.add(node);
            inorder(node.right, list);
        }
    }
}

