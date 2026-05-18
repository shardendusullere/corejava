package com.array;

import java.util.HashSet;
import java.util.Set;

public class DSA9 {
    public static void main(String[] args) {

        int[] arr = {2, 1, 33, 5, 3, 2, 33};
        Set<Integer> seen = new HashSet<>();

        for (int num : arr) {
            if (seen.contains(num)) {
                System.out.println(num); // First duplicate found
                return;
            }
            seen.add(num);
        }

        // No duplicate found
    }
}
