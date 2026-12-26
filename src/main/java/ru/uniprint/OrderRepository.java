package ru.uniprint;

import java.util.List;

public interface OrderRepository {
    /** Throws a runtime exception if the order could not be saved. */
    void save(PrintOrder order);

    /** Returns an immutable snapshot in submission order. */
    List<PrintOrder> findAll();

    void clear();
}
