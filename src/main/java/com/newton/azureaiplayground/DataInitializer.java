package com.newton.azureaiplayground;

import com.newton.azureaiplayground.wallet.Stock;
import com.newton.azureaiplayground.wallet.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final StockRepository stockRepository;

    @Override
    public void run(String... args) {
        if (stockRepository.count() == 0) {
            log.info("Initializing sample wallet data...");

            stockRepository.saveAll(List.of(
                    new Stock("AAPL", "Apple Inc.", 50, BigDecimal.valueOf(150.00)),
                    new Stock("GOOGL", "Alphabet Inc.", 10, BigDecimal.valueOf(2500.00)),
                    new Stock("MSFT", "Microsoft Corporation", 25, BigDecimal.valueOf(350.00)),
                    new Stock("TSLA", "Tesla Inc.", 15, BigDecimal.valueOf(200.00)),
                    new Stock("AMZN", "Amazon.com Inc.", 5, BigDecimal.valueOf(3000.00))
            ));

            log.info("Sample wallet data initialized successfully!");
        }
    }
}
