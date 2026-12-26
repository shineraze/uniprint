package ru.uniprint;

import java.util.ArrayList;
import java.util.List;

public class PrintService {
    public static List<String> history = new ArrayList<>();

    public String submit(
            String type,
            int pages,
            String customer,
            boolean urgent,
            boolean delivery) {
        if (pages < 1 || pages > 500) {
            throw new IllegalArgumentException("Expected 1 to 500 pages");
        }
        if (!"BW".equals(type) && !"COLOR".equals(type)) {
            throw new IllegalArgumentException("Unknown print type: " + type);
        }
        if (!"STAFF".equals(customer) && !"STUDENT".equals(customer)) {
            throw new IllegalArgumentException("Unknown customer: " + customer);
        }

        double total = pages * ("BW".equals(type) ? 5 : 15);
        if ("STUDENT".equals(customer)) {
            total -= total * 0.1;
        }
        if (urgent) {
            total += 100;
        }
        if (delivery) {
            total += 200;
        }

        String order = type + ";" + pages
                + ";" + customer + ";" + total;
        history.add(order);

        System.out.println("Order created");
        System.out.println("Price: " + total);

        return "OK:" + total;
    }

    public void printReport() {
        for (String order : history) {
            System.out.println(order);
        }
    }

    public void clearHistory() {
        history.clear();
    }
}
