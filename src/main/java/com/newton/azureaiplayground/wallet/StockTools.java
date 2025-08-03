package com.newton.azureaiplayground.wallet;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Component
@Slf4j
public class StockTools {

    /**
     * Get current stock price for a given symbol
     */
    @Tool(description = "Get the current stock price for a given stock symbol")
    public StockPrice getCurrentStockPrice(String symbol) {
        log.info("Getting current price for symbol: {}", symbol);

        BigDecimal mockPrice = generateMockPrice(symbol);
        return new StockPrice(symbol, mockPrice, LocalDate.now());
    }

    /**
     * Get historical stock prices for a given symbol and number of days
     */
    @Tool(description = "Get historical stock prices for a given symbol over specified number of days")
    public List<StockPrice> getHistoricalStockPrices(String symbol, int days) {
        log.info("Get historical stock prices for symbol {} over {} days", symbol, days);

        return generateMockHistoricalPrices(symbol, days);
    }

    // Helper methods for mock data generation
    private BigDecimal generateMockPrice(String symbol) {
        Map<String, BigDecimal> mockPrices = Map.of(
                "AAPL", BigDecimal.valueOf(175.50),
                "GOOGL", BigDecimal.valueOf(2800.75),
                "MSFT", BigDecimal.valueOf(380.25),
                "TSLA", BigDecimal.valueOf(245.80),
                "AMZN", BigDecimal.valueOf(3200.40)
        );

        return mockPrices.getOrDefault(symbol, BigDecimal.ZERO);
    }

    private List<StockPrice> generateMockHistoricalPrices(String symbol, int days) {
        BigDecimal basePrice = generateMockPrice(symbol);
        return IntStream.range(0, days)
                .mapToObj(i -> {
                    LocalDate date = LocalDate.now().minusDays(i);
                    BigDecimal variation = BigDecimal.valueOf((Math.random() - 0.5) * 20);
                    BigDecimal price = basePrice.add(variation);
                    return new StockPrice(symbol, price, date);
                })
                .toList();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockPrice {
        private String symbol;
        private BigDecimal price;
        private LocalDate date;
    }
}
