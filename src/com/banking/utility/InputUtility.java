package com.banking.utility;

import java.util.Scanner;

public class InputUtility {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static String readString(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    public static String readRequiredString(String prompt) {
        String text = readString(prompt);
        while (text.isEmpty()) {
            System.out.println("This field cannot be empty.");
            text = readString(prompt);
        }
        return text;
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public static long readLong(String prompt) {
        while (true) {
            try {
                return Long.parseLong(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readString(prompt));
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.println("Please enter a normal number.");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}