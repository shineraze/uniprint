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
        PrintOrder order = PrintOrder.from(type, pages, customer, urgent, delivery);
        String total = order.total().toPlainString();
        history.add(type + ";" + pages + ";" + customer + ";" + total);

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
