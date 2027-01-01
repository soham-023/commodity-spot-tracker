package io.github.soham023.spottracker.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CsvCellTest {

    @Test
    void nullBecomesAnEmptyCell() {
        assertThat(PriceController.csvCell(null)).isEmpty();
    }

    @Test
    void plainTextIsLeftAlone() {
        assertThat(PriceController.csvCell("Nizamabad")).isEqualTo("Nizamabad");
    }

    @Test
    void commaIsQuoted() {
        assertThat(PriceController.csvCell("Sangli, Maharashtra")).isEqualTo("\"Sangli, Maharashtra\"");
    }

    @Test
    void embeddedQuotesAreDoubled() {
        assertThat(PriceController.csvCell("Rajapore \"bold\"")).isEqualTo("\"Rajapore \"\"bold\"\"\"");
    }

    @Test
    void lineBreaksAreQuotedSoTheRowStaysIntact() {
        assertThat(PriceController.csvCell("Farmer\nPolished")).isEqualTo("\"Farmer\nPolished\"");
        assertThat(PriceController.csvCell("Farmer\r\nPolished")).isEqualTo("\"Farmer\r\nPolished\"");
    }
}
