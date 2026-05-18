package com.array;

import java.util.Arrays;

public class DSA5 {

    public static void main(String[] args) {

        int[] arr = {22, 55, 4, 8, 21, 1, 9, 3, 7, 2};
        int target = 7;

        Arrays.sort(arr);   // Important Step

        int left = 0, right = arr.length - 1;

        while (left <= right) {

            int mid = left + (right - left) / 2;

            if (arr[mid] == target) {
                System.out.println("Found at index: " + mid);
                return;
            } else if (arr[mid] < target)
                left = mid + 1;
            else
                right = mid - 1;
        }

        System.out.println("Not Found");
    }
}