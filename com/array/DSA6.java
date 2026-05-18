package com.array;

public class DSA6 {
    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5,7};
        int n = arr.length + 1;
        int totalSum = n * (n + 1) / 2;
        int currentSum = 0;
        for (int num : arr) {
            currentSum += num;
        }
        int missingNumber = totalSum - currentSum;
        System.out.println(missingNumber);
    }
}
