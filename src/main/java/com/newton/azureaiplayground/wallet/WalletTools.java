package com.newton.azureaiplayground.wallet;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WalletTools {

    private final StockRepository stockRepository;

    /**
     * Get all stocks in the wallet
     */
    @Tool(description = "Get all stocks currently held in the investment wallet")
    public List<Stock> getWalletStocks() {
        log.info("Retrieving all wallet stocks");
        return stockRepository.findAll();
    }

    /**
     * Get specific stock from wallet by symbol
     */
    @Tool(description = "Get a specific stock from the wallet by its symbol")
    public Stock getStockFromWallet(String symbol) {
        log.info("Getting stock from wallet: {}", symbol);
        return stockRepository.findBySymbol(symbol)
                .orElse(null);
    }
}
