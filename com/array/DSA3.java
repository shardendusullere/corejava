package com.array;

import java.util.*;

public class DSA3 {

    public static void main(String[] args) {

        int target = 20;
        int[] arr = {5, 10, 15, 7, 10, 20, 13, 4, 6, 8};

        Map<Integer, Integer> map = new HashMap<>();

        for (int i = 0; i < arr.length; i++) {

            int complement = target - arr[i];

            if (map.containsKey(complement)) {
                System.out.println(
                        "Pair Found: (" + complement + ", " + arr[i] + ")"
                );
            }

            map.put(arr[i], i);
        }
    }
}