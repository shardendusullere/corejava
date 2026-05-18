package com.array;

public class DSA7 {

    public static void main(String[] args) {

        int[] arr = {1, 2, 3, 4, 5, 6, 7, 8, 9};

        int count = 0;

        // Step 1: Count odd numbers
        for (int num : arr) {
            if (num % 2 != 0) count++;
        }

        int[] result = new int[count];
        int index = 0;

        // Step 2: Store odd numbers
        for (int num : arr) {
            if (num % 2 != 0) {
                result[index++] = num;
            }
        }

        // Step 3: Print result
        System.out.println("Odd Numbers:");
        for (int num : result) {
            System.out.print(num + " ");
        }
    }
}