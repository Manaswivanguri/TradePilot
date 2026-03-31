package com.tradepilot.controller;

import com.tradepilot.entity.Transaction;
import com.tradepilot.entity.Holding;
import com.tradepilot.entity.User;
import com.tradepilot.repository.TransactionRepository;
import com.tradepilot.repository.HoldingRepository;
import com.tradepilot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trade")
@CrossOrigin("*")
public class TradeController {

    @Autowired
    private UserService userService;

    @Autowired
    private HoldingRepository holdingRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // ------------------ Buy Crypto ------------------
    @PostMapping("/buy")
    public String buyCrypto(@RequestParam String email,
                            @RequestParam String coin,
                            @RequestParam double amount,
                            @RequestParam double price) {

        User user = userService.getUserByEmail(email);
        if (user == null) return "User not found";

        if (user.getBalance() < amount) return "Insufficient balance";

        double quantity = amount / price;

        List<Holding> existing = holdingRepository.findByUserAndCoinName(user, coin);

        Holding holding;

        if (!existing.isEmpty()) {
            holding = existing.get(0);

            for (int i = 1; i < existing.size(); i++) {
                holding.setQuantity(holding.getQuantity() + existing.get(i).getQuantity());
                holdingRepository.delete(existing.get(i));
            }

            holding.setQuantity(holding.getQuantity() + quantity);
            holding.setBuyPrice(price);

        } else {
            holding = new Holding();
            holding.setCoinName(coin);
            holding.setQuantity(quantity);
            holding.setBuyPrice(price);
            holding.setUser(user);
        }

        holdingRepository.save(holding);

        user.setBalance(user.getBalance() - amount);
        userService.save(user);

        // Save Transaction
        Transaction tx = new Transaction();
        tx.setCoinName(coin);
        tx.setQuantity(quantity);
        tx.setPrice(price);
        tx.setType("BUY");
        tx.setUser(user);

        transactionRepository.save(tx);

        return "Bought " + quantity + " " + coin;
    }

    // ------------------ Sell Crypto ------------------
    @PostMapping("/sell")
    public String sellCrypto(@RequestParam String email,
                             @RequestParam String coin,
                             @RequestParam double quantity,
                             @RequestParam double price) {

        User user = userService.getUserByEmail(email);
        if (user == null) return "User not found";

        List<Holding> holdings = holdingRepository.findByUserAndCoinName(user, coin);

        if (holdings.isEmpty()) return "No holdings found";

        Holding holding = holdings.get(0);

        if (holding.getQuantity() < quantity) return "Not enough quantity to sell";

        double sellAmount = quantity * price;

        holding.setQuantity(holding.getQuantity() - quantity);

        if (holding.getQuantity() == 0) {
            holdingRepository.delete(holding);
        } else {
            holdingRepository.save(holding);
        }

        user.setBalance(user.getBalance() + sellAmount);
        userService.save(user);

        // Save Transaction
        Transaction tx = new Transaction();
        tx.setCoinName(coin);
        tx.setQuantity(quantity);
        tx.setPrice(price);
        tx.setType("SELL");
        tx.setUser(user);

        transactionRepository.save(tx);

        return "Sold " + quantity + " " + coin;
    }

    // ------------------ Portfolio ------------------
    @GetMapping("/portfolio")
    public Object portfolio(@RequestParam String email) {
        User user = userService.getUserByEmail(email);
        if (user == null) return "User not found";

        List<Holding> holdings = holdingRepository.findByUser(user);

        return new PortfolioResponse(user.getBalance(), holdings);
    }

    // ------------------ Portfolio Response ------------------
    static class PortfolioResponse {
        private double balance;
        private List<Holding> holdings;

        public PortfolioResponse(double balance, List<Holding> holdings) {
            this.balance = balance;
            this.holdings = holdings;
        }

        public double getBalance() {
            return balance;
        }

        public List<Holding> getHoldings() {
            return holdings;
        }
    }
}