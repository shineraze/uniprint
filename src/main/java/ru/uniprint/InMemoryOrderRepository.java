package ru.uniprint;

import java.util.ArrayList;
import java.util.List;

public class InMemoryOrderRepository implements OrderRepository {
    private final List<PrintOrder> orders = new ArrayList<>();

    @Override
    public void save(PrintOrder order) {
        orders.add(order);
    }

    @Override
    public List<PrintOrder> findAll() {
        return List.copyOf(orders);
    }

    @Override
    public void clear() {
        orders.clear();
    }
}
