package com.array;

import java.util.HashMap;
import java.util.Map;

public class DSA10 {
    public static void main(String[] args) {
        int[] arr = {1, 3, 6, 2, 8, 12, 9, 4, 6, 12, 5, 4, 8, 12};
        Map<Integer, Integer> map = new HashMap<>();
        int duplicateCount = 0;

        for (int num : arr) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        for (int value : map.values()) {
            if (value > 1) {
                duplicateCount += (value - 1);
            }
        }
        System.out.println(map);


    }
}

