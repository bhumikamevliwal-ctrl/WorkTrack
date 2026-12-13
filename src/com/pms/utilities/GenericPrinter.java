package com.pms.utilities;

import java.util.List;

public class GenericPrinter {
    public static <T> void printAll(List<T> items, String title) {
        System.out.println("\n--- " + title + " ---");
        if (items == null || items.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        items.forEach(System.out::println); // Uses Method Reference (Unit V)
    }
}