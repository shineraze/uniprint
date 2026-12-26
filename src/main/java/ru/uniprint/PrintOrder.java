package ru.uniprint;

public record PrintOrder(PrintType type, int pages, Customer customer, boolean urgent, boolean delivery) {
    private static final int URGENCY_FEE = 100;
    private static final int DELIVERY_FEE = 200;

    public enum PrintType {
        BW(5), COLOR(15);

        private final int rublesPerPage;

        PrintType(int rublesPerPage) {
            this.rublesPerPage = rublesPerPage;
        }
    }

    public enum Customer {
        STAFF(0), STUDENT(10), TEACHER(15);

        private final int discountPercent;

        Customer(int discountPercent) {
            this.discountPercent = discountPercent;
        }
    }

    public PrintOrder {
        if (type == null || customer == null) {
            throw new IllegalArgumentException("Print type and customer are required");
        }
        if (pages < 1 || pages > 500) {
            throw new IllegalArgumentException("Expected 1 to 500 pages");
        }
    }

    public static PrintOrder from(String type, int pages, String customer, boolean urgent, boolean delivery) {
        return new PrintOrder(type == null ? null : PrintType.valueOf(type), pages,
                customer == null ? null : Customer.valueOf(customer), urgent, delivery);
    }

    public double total() {
        double total = pages * type.rublesPerPage;
        total -= total * customer.discountPercent / 100.0;

        if (urgent) {
            total += URGENCY_FEE;
        }
        if (delivery) {
            total += DELIVERY_FEE;
        }
        return total;
    }
}
