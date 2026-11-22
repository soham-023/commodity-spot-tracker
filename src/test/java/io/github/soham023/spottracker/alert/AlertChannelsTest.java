package io.github.soham023.spottracker.alert;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.soham023.spottracker.source.HttpFetcher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AlertChannelsTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpFetcher http = mock(HttpFetcher.class);
    private final Alert alert = new Alert("TURMERIC", LocalDate.of(2026, 11, 11), AlertKind.BASIS, "2026-12",
            AlertFlag.WIDE_SPREAD, new BigDecimal("4.25"), "Basis is wide", Instant.parse("2026-11-11T13:00:00Z"));

    @Test
    void telegramIsEnabledOnlyWithTokenAndChat() {
        assertThat(telegram(new AlertProperties("token", "42", null)).isEnabled()).isTrue();
        assertThat(telegram(new AlertProperties("token", " ", null)).isEnabled()).isFalse();
        assertThat(telegram(new AlertProperties(null, "42", null)).isEnabled()).isFalse();
    }

    @Test
    void telegramPostsMessageToTheBotApi() throws Exception {
        telegram(new AlertProperties("abc", "42", null)).send(alert);

        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(http).postJson(eq("https://api.telegram.org/botabc/sendMessage"), body.capture(), any(Duration.class));
        JsonNode json = mapper.readTree(body.getValue());
        assertThat(json.get("chat_id").asText()).isEqualTo("42");
        assertThat(json.get("text").asText()).endsWith("Basis is wide");
        assertThat(json.get("disable_web_page_preview").asBoolean()).isTrue();
    }

    @Test
    void webhookIsEnabledOnlyWithAUrl() {
        assertThat(webhook(new AlertProperties(null, null, "https://hooks.example/x")).isEnabled()).isTrue();
        assertThat(webhook(new AlertProperties(null, null, "")).isEnabled()).isFalse();
    }

    @Test
    void webhookPostsStructuredPayload() throws Exception {
        webhook(new AlertProperties(null, null, "https://hooks.example/x")).send(alert);

        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(http).postJson(eq("https://hooks.example/x"), body.capture(), any(Duration.class));
        JsonNode json = mapper.readTree(body.getValue());
        assertThat(json.get("text").asText()).isEqualTo("Basis is wide");
        assertThat(json.get("commodity").asText()).isEqualTo("TURMERIC");
        assertThat(json.get("date").asText()).isEqualTo("2026-11-11");
        assertThat(json.get("kind").asText()).isEqualTo("BASIS");
        assertThat(json.get("label").asText()).isEqualTo("2026-12");
        assertThat(json.get("flag").asText()).isEqualTo("WIDE_SPREAD");
        assertThat(json.get("spreadPct").decimalValue()).isEqualByComparingTo("4.25");
    }

    @Test
    void channelsHaveStableNames() {
        AlertProperties none = new AlertProperties(null, null, null);
        assertThat(telegram(none).name()).isEqualTo("telegram");
        assertThat(webhook(none).name()).isEqualTo("webhook");
    }

    private TelegramAlertChannel telegram(AlertProperties props) {
        return new TelegramAlertChannel(props, http, mapper);
    }

    private WebhookAlertChannel webhook(AlertProperties props) {
        return new WebhookAlertChannel(props, http, mapper);
    }
}
