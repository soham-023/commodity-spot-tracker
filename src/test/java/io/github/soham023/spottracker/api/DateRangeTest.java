package io.github.soham023.spottracker.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateRangeTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 11);

    @Test
    void defaultsToTheLastNDaysEndingToday() {
        DateRange range = DateRange.of(null, null, TODAY, 30);
        assertThat(range.from()).isEqualTo(TODAY.minusDays(30));
        assertThat(range.to()).isEqualTo(TODAY);
    }

    @Test
    void defaultStartIsMeasuredFromAnExplicitEnd() {
        LocalDate to = LocalDate.of(2026, 1, 31);
        DateRange range = DateRange.of(null, to, TODAY, 10);
        assertThat(range.from()).isEqualTo(LocalDate.of(2026, 1, 21));
        assertThat(range.to()).isEqualTo(to);
    }

    @Test
    void keepsExplicitBoundsAndAllowsASingleDay() {
        DateRange range = DateRange.of(TODAY, TODAY, TODAY, 30);
        assertThat(range.from()).isEqualTo(TODAY);
        assertThat(range.to()).isEqualTo(TODAY);
    }

    @Test
    void rejectsFromAfterTo() {
        assertThatThrownBy(() -> DateRange.of(TODAY.plusDays(1), TODAY, TODAY, 30))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("must not be after");
    }

    @Test
    void acceptsTheMaximumSpanAndRejectsOneDayMore() {
        LocalDate end = TODAY;
        assertThat(DateRange.of(end.minusDays(DateRange.MAX_DAYS), end, TODAY, 30).from())
                .isEqualTo(end.minusDays(DateRange.MAX_DAYS));
        assertThatThrownBy(() -> DateRange.of(end.minusDays(DateRange.MAX_DAYS + 1), end, TODAY, 30))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining(String.valueOf(DateRange.MAX_DAYS));
    }
}
