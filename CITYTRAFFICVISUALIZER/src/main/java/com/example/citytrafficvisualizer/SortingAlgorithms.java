package com.example.citytrafficvisualizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class SortingAlgorithms {
    public static void quickSort(List<VehicleNode> arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    private static int partition(List<VehicleNode> arr, int low, int high) {

        int randomPivotIndex = low + (int)(Math.random() * (high - low + 1));
        Collections.swap(arr, randomPivotIndex, high);

        double pivot = arr.get(high).speed;
        int i = low - 1;
        for (int j = low; j < high; j++) {

            if (arr.get(j).speed > pivot) {
                i++;
                Collections.swap(arr, i, j);
            }
        }
        Collections.swap(arr, i + 1, high);
        return i + 1;
    }

//
//    public static void mergeSort(List<TrafficSignalBST.SignalNode> arr, int l, int r) {
//        if (l < r) {
//            int m = l + (r - l) / 2;
//            mergeSort(arr, l, m);
//            mergeSort(arr, m + 1, r);
//            merge(arr, l, m, r);
//        }
//    }

//    private static void merge(List<TrafficSignalBST.SignalNode> arr, int l, int m, int r) {
//        List<TrafficSignalBST.SignalNode> left = new ArrayList<>(arr.subList(l, m + 1));
//        List<TrafficSignalBST.SignalNode> right = new ArrayList<>(arr.subList(m + 1, r + 1));
//
//        int i = 0, j = 0, k = l;
//        while (i < left.size() && j < right.size()) {
//            if (left.get(i).timer <= right.get(j).timer) {
//                arr.set(k++, left.get(i++));
//            } else {
//                arr.set(k++, right.get(j++));
//            }
//        }
//        while (i < left.size()) arr.set(k++, left.get(i++));
//        while (j < right.size()) arr.set(k++, right.get(j++));
//    }
}
