package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ReportGeneratorTest {

    private final ReportGenerator reports = new ReportGenerator();

    @Test
    void generateTypesAndDefault() {
        assertEquals("daily:a:b", reports.generate("DAILY", "a", "b"));
        assertEquals("weekly:a:b", reports.generate("WEEKLY", "a", "b"));
        assertEquals("monthly:a:b", reports.generate("MONTHLY", "a", "b"));
        assertEquals("annual:a:b", reports.generate("ANNUAL", "a", "b"));
        assertEquals("custom:x:a:b", reports.generate("x", "a", "b"));
    }

    @Test
    void generateNullRange() {
        assertThrows(IllegalArgumentException.class, () -> reports.generate("DAILY", null, "b"));
        assertThrows(IllegalArgumentException.class, () -> reports.generate("DAILY", "a", null));
    }

    @Test
    void formatCsvJsonOnly() {
        assertEquals("csv:data", reports.formatOutput("data", "CSV"));
        assertEquals("json:data", reports.formatOutput("data", "JSON"));
    }

    @Test
    void formatUnknownUsesBuggyFallback() {
        assertEquals("unreachable-intent", reports.formatOutput("data", "YAML"));
    }
}
