package com.array;

public class DSA4 {

    public static void main(String[] args) {

        int first = Integer.MIN_VALUE;
        int second = Integer.MIN_VALUE;

        int[] arr = {2, 8, 16, 4};

        for (int num : arr) {
            if (num > first) {
                second = first;
                first = num;
            } else if (num > second && num != first) {
                second = num;
            }
        }
        System.out.print(second);


    }

}
