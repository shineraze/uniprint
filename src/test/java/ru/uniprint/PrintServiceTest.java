package ru.uniprint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PrintServiceTest {
    private PrintService service;

    @BeforeEach
    void setUp() {
        service = new PrintService();
        service.clearHistory();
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
        var before = List.copyOf(PrintService.history);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.submit(type, pages, customer, false, false)),
                () -> assertEquals(before, PrintService.history)
        );
    }

    @Test
    void independentHistories() {
        PrintService other = new PrintService();
        service.submit("BW", 10, "STAFF", false, false);
        other.clearHistory();
        assertEquals(1, PrintService.history.size());
    }

    @Test
    void saveFailureIsReported() {
        var original = PrintService.history;
        try {
            PrintService.history = List.of();
            assertThrows(UnsupportedOperationException.class,
                    () -> service.submit("BW", 10, "STAFF", false, false));
        } finally {
            PrintService.history = original;
        }
    }

    private void assertAmount(double expected, String result) {
        assertTrue(result.startsWith("OK:"));
        assertEquals(expected, Double.parseDouble(result.substring(3)), 0.000001);
        assertEquals(1, PrintService.history.size());
    }
}
