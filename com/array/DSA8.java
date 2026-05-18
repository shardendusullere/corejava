package com.array;

import java.util.HashSet;
import java.util.Set;

public class DSA8 {
    public static void main(String[] args) {

        int[] arr = {2, 4, 6, 3, 2, 9, 7, 4, 7, 6};
        Set<Integer> seen = new HashSet<>();
        Set<Integer> duplicates = new HashSet<>();

        for (int num : arr) {
            if (!seen.add(num)) {   // add() returns false if already present
                duplicates.add(num);
            }
        }
        System.out.println(seen);
        System.out.println(duplicates);
    }

}

