package com.string;

public class DSS4 {

    public static void main(String[] args) {

        String s = "aabbcdde";

        int[] count = new int[256];

        // Step 1: Count frequency
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i)]++;
        }

        // Step 2: Find first non-repeating char
        for (int i = 0; i < s.length(); i++) {
            if (count[s.charAt(i)] == 1) {
                System.out.println("First Non-Repeating Character: " + s.charAt(i));
                return;
            }
        }

        System.out.println("No unique character found");
    }
}