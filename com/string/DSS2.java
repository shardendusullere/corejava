package com.string;

public class DSS2 {
    public static void main(String[] args) {
        String s = "abcd";
        System.out.println(s);
        char[] ch = s.toCharArray();
        int left = 0, right = ch.length - 1;

        while (left < right) {
            char temp = ch[left];
            ch[left] = ch[right];
            ch[right] = temp;
            left++;
            right--;
        }
        for (char c : ch) {
            System.out.print(c + " ");
        }
    }
}
