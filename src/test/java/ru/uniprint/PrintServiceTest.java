package ru.uniprint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PrintServiceTest {
    private PrintService service;

    @BeforeEach
    void setUp() {
        service = new PrintService();
    }

    @Test
    void blackAndWhiteForStaff() {
        assertAmount(50.0, service.submit("BW", 10, "STAFF", false, false));
    }

    @Test
    void blackAndWhiteForStudent() {
        assertAmount(45.0, service.submit("BW", 10, "STUDENT", false, false));
    }

    @Test
    void colorWithDelivery() {
        assertAmount(350.0, service.submit("COLOR", 10, "STAFF", false, true));
    }

    @Test
    void urgentColorForStudent() {
        assertAmount(235, service.submit("COLOR", 10, "STUDENT", true, false));
    }

    @ParameterizedTest
    @CsvSource({
            "COLOR, 10, STAFF,   false, false, 150",
            "BW,     1, STUDENT, false, false, 4.50",
            "COLOR,500, STAFF,   false, false, 7500",
            "COLOR, 10, STUDENT, true,  true,  435",
            "BW,    10, STAFF,   true,  true,  350",
            "BW,    10, STUDENT, true,  true,  345"
    })
    void price(String type, int pages, String customer, boolean urgent, boolean delivery, double expected) {
        assertAmount(expected, service.submit(type, pages, customer, urgent, delivery));
    }

    @ParameterizedTest
    @CsvSource({
            "BW,      0, STAFF",
            "BW,    -10, STAFF",
            "BW,    501, STAFF",
            "PHOTO,  10, STAFF",
            "BW,     10, OTHER",
            "      , 10, STAFF",
            "BW,     10,      "
    })
    void rejectsWithoutSaving(String type, int pages, String customer) {
        service.submit("BW", 1, "STAFF", false, false);
        var before = service.history();

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.submit(type, pages, customer, false, false)),
                () -> assertEquals(before, service.history())
        );
    }

    @Test
    void independentHistories() {
        PrintService other = new PrintService();
        service.submit("BW", 10, "STAFF", false, false);
        assertTrue(other.history().isEmpty());
        other.submit("COLOR", 1, "STAFF", false, false);
        other.clearHistory();
        assertTrue(other.history().isEmpty());
        assertEquals(1, service.history().size());
    }

    @Test
    void saveFailureIsReported() {
        var failure = new IllegalStateException("Storage unavailable");
        var failingService = new PrintService(new InMemoryOrderRepository() {
            @Override
            public void save(PrintOrder order) {
                throw failure;
            }
        });

        var thrown = assertThrows(IllegalStateException.class,
                () -> failingService.submit("BW", 10, "STAFF", false, false));
        assertSame(failure, thrown);
        assertTrue(failingService.history().isEmpty());
    }

    @Test
    void historyPreservesOptionsAndOrder() {
        service.submit("COLOR", 10, "STUDENT", true, false);
        service.submit("BW", 2, "STAFF", false, true);

        var history = service.history();
        assertEquals(2, history.size());
        assertEquals(new PrintOrder(PrintOrder.PrintType.COLOR, 10, PrintOrder.Customer.STUDENT,
                true, false), history.get(0));
        assertEquals(new PrintOrder(PrintOrder.PrintType.BW, 2, PrintOrder.Customer.STAFF,
                false, true), history.get(1));
    }

    @Test
    void historyIsAnImmutableSnapshot() {
        service.submit("BW", 1, "STAFF", false, false);
        var snapshot = service.history();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        service.clearHistory();
        assertTrue(service.history().isEmpty());
        assertEquals(1, snapshot.size());
    }

    @ParameterizedTest
    @CsvSource({
            "BW,     1, false, false,   4.25",
            "COLOR, 10, true,  true,  427.50"
    })
    void teacherDiscountOnlyOnPrinting(String type, int pages, boolean urgent, boolean delivery, double expected) {
        assertAmount(expected, service.submit(type, pages, "TEACHER", urgent, delivery));
        assertEquals("TEACHER", service.history().get(0).customer().name());
    }

    private void assertAmount(double expected, String result) {
        assertTrue(result.startsWith("OK:"));
        assertEquals(expected, Double.parseDouble(result.substring(3)), 0.000001);
        assertEquals(1, service.history().size());
        assertEquals(expected, service.history().get(0).total().doubleValue(), 0.000001);
    }
}
