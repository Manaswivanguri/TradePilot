package com.tradepilot.market;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/market")
@CrossOrigin("*")
public class MarketController {

    private static double bitcoin = 8450000;
    private static double ethereum = 288000;
    private static double solana = 14500;

    @GetMapping("/prices")
    public Map<String, Object> getPrices() {

        Random random = new Random();

        bitcoin += bitcoin * ((random.nextDouble() - 0.5) / 100);
        ethereum += ethereum * ((random.nextDouble() - 0.5) / 100);
        solana += solana * ((random.nextDouble() - 0.5) / 100);

        Map<String, Object> prices = new HashMap<>();

        prices.put("bitcoin", Math.round(bitcoin));
        prices.put("ethereum", Math.round(ethereum));
        prices.put("solana", Math.round(solana));

        return prices;
    }
}