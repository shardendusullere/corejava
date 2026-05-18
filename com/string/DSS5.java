package com.string;

public class DSS5 {

    public static void main(String[] args) {

        String s = "shardendu";

        boolean[] visited = new boolean[256];
//        StringBuilder result = new StringBuilder();
        String result = "";
        for (int i = 0; i < s.length(); i++) {

            char ch = s.charAt(i);

            if (!visited[ch]) {
                visited[ch] = true;
//                result.append(ch);
                result = result + ch;
            }
        }

        System.out.println("After removing duplicates: " + result.toString());
    }
}