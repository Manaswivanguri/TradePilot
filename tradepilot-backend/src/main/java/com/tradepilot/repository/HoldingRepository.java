package com.tradepilot.repository;

import com.tradepilot.entity.Holding;
import com.tradepilot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {

    List<Holding> findByUser(User user);

    List<Holding> findByUserAndCoinName(User user, String coinName);
}