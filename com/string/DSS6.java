package com.string;

import java.util.Stack;

public class DSS6 {

    public static void main(String[] args) {

        String str = "{[()]}";

        Stack<Character> stack = new Stack<>();

        for (int i = 0; i < str.length(); i++) {

            char ch = str.charAt(i);

            if (ch == '(')
                stack.push(')');

            else if (ch == '{')
                stack.push('}');

            else if (ch == '[')
                stack.push(']');

            else {
                if (stack.isEmpty() || stack.pop() != ch) {
                    System.out.println("Invalid Parentheses");
                    return;
                }
            }
        }

        if (stack.isEmpty())
            System.out.println("Valid Parentheses");
        else
            System.out.println("Invalid Parentheses");
    }
}