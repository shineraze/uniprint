package ru.uniprint;

import java.util.List;
import java.util.Objects;

public class PrintService {
    private final OrderRepository repository;

    public PrintService() {
        this(new InMemoryOrderRepository());
    }

    public PrintService(OrderRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    /**
     * @return OK: followed by the amount in rubles, after a successful save
     * @throws IllegalArgumentException if the order is invalid
     */
    public String submit(
            String type,
            int pages,
            String customer,
            boolean urgent,
            boolean delivery) {
        PrintOrder order = PrintOrder.from(type, pages, customer, urgent, delivery);
        String total = order.total().toPlainString();
        repository.save(order);
        return "OK:" + total;
    }

    public List<PrintOrder> history() {
        return repository.findAll();
    }

    public void printReport() {
        for (PrintOrder order : history()) {
            System.out.printf("%s;%d;%s;%s%n", order.type(), order.pages(),
                    order.customer(), order.total().toPlainString());
        }
    }

    public void clearHistory() {
        repository.clear();
    }
}
