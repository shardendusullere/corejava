package com.string;

public class DSS {
    public static void main(String[] args) {

        String s = "madam";

        if (s == null) {
            System.out.println("String is null");
            return;
        }

        int left = 0;
        int right = s.length() - 1;
        boolean isPalindrome = true;

        while (left < right) {

            if (s.charAt(left) != s.charAt(right)) {
                isPalindrome = false;
                break;
            }

            left++;
            right--;
        }

        if (isPalindrome)
            System.out.println("Palindrome");
        else
            System.out.println("Not Palindrome");
    }
}