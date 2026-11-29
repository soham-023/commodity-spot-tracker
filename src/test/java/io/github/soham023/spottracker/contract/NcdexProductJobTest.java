package io.github.soham023.spottracker.contract;

import io.github.soham023.spottracker.ingest.SourceRunResult;
import io.github.soham023.spottracker.ingest.SnapshotWriter;
import io.github.soham023.spottracker.source.ncdex.NcdexProductPage;
import io.github.soham023.spottracker.source.ncdex.NcdexProductSource;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NcdexProductJobTest {

    @Test
    void fetchedCountIncludesTheLastTradedQuote() throws Exception {
        NcdexProductPage page = new NcdexProductPage("TMCFGRNZM", new BigDecimal("25398"), new BigDecimal("432"),
                List.of(LocalDate.of(2026, 12, 18), LocalDate.of(2027, 4, 16)), List.of(), List.of());
        NcdexProductSource source = mock(NcdexProductSource.class);
        when(source.fetch()).thenReturn(page);
        ContractDataWriter writer = mock(ContractDataWriter.class);
        when(writer.upsert(any(), any(), any())).thenReturn(new SnapshotWriter.Counts(3, 0));
        Clock clock = Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneId.of("Asia/Kolkata"));

        SourceRunResult result = new NcdexProductJob(source, writer, clock).run();

        assertThat(result.fetched()).isEqualTo(3);
        assertThat(result.inserted()).isLessThanOrEqualTo(result.fetched());
    }
}
