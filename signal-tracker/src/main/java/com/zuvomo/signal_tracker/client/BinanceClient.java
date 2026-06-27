package com.zuvomo.signal_tracker.client;

import com.zuvomo.signal_tracker.exception.ValidationException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.Map;

@Component
public class BinanceClient {

    private final RestClient restClient;

    public BinanceClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.binance.com")
                .build();
    }

    @SuppressWarnings("unchecked")
    public BigDecimal getLivePrice(String symbol) {
        try {
            Map<String, String> response = restClient.get()
                    .uri("/api/v3/ticker/price?symbol=" + symbol.toUpperCase())
                    .retrieve()
                    .body(Map.class);

            if (response == null || !response.containsKey("price")) {
                throw new ValidationException("Could not fetch price for symbol: " + symbol);
            }

            return new BigDecimal(response.get("price"));

        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new ValidationException("Invalid symbol or Binance API error: " + symbol);
        }
    }
}