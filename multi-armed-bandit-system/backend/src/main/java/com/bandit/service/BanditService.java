package com.bandit.service;

import com.bandit.algorithm.*;
import com.bandit.model.Bandit;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BanditService
 *
 * Core business logic for managing bandit instances.
 * Stores state in-memory (ConcurrentHashMap for thread safety).
 * Handles arm selection, reward recording, and stats retrieval.
 */
@Service
public class BanditService {

    // In-memory store: banditId -> Bandit instance
    private final Map<String, Bandit> bandits = new ConcurrentHashMap<>();

    private final ThompsonSampling thompsonSampling;
    private final UCBAlgorithm ucbAlgorithm;
    private final EpsilonGreedy epsilonGreedy;

    public BanditService(ThompsonSampling thompsonSampling,
                         UCBAlgorithm ucbAlgorithm,
                         EpsilonGreedy epsilonGreedy) {
        this.thompsonSampling = thompsonSampling;
        this.ucbAlgorithm = ucbAlgorithm;
        this.epsilonGreedy = epsilonGreedy;
    }

    /**
     * Create a new bandit instance with the given arms and algorithm.
     */
    public Bandit createBandit(String name, List<String> arms, String algorithm) {
        Bandit bandit = new Bandit(name, arms, algorithm);
        bandits.put(bandit.getId(), bandit);
        return bandit;
    }

    /**
     * Select an arm using the bandit's configured algorithm.
     * Increments total pull count.
     */
    public String selectArm(String banditId) {
        Bandit bandit = getBandit(banditId);
        bandit.incrementTotalPulls();
        return getAlgorithm(bandit.getAlgorithm()).selectArm(bandit);
    }

    /**
     * Record a reward (0 or 1) for a given arm.
     * Updates posterior distribution for Thompson Sampling.
     */
    public void recordReward(String banditId, String arm, int reward) {
        Bandit bandit = getBandit(banditId);
        Bandit.ArmStats stats = bandit.getArmStats().get(arm);
        if (stats == null) throw new IllegalArgumentException("Unknown arm: " + arm);
        stats.recordReward(reward);
    }

    /**
     * Return full stats for a bandit: per-arm win rates, pulls, total pulls.
     */
    public Map<String, Object> getStats(String banditId) {
        Bandit bandit = getBandit(banditId);
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> armData = new LinkedHashMap<>();

        for (Map.Entry<String, Bandit.ArmStats> entry : bandit.getArmStats().entrySet()) {
            Bandit.ArmStats stats = entry.getValue();
            Map<String, Object> armInfo = new LinkedHashMap<>();
            armInfo.put("pulls", stats.getPulls());
            armInfo.put("wins", stats.getWins());
            armInfo.put("winRate", Math.round(stats.getWinRate() * 1000.0) / 1000.0);
            armData.put(entry.getKey(), armInfo);
        }

        result.put("banditId", banditId);
        result.put("name", bandit.getName());
        result.put("algorithm", bandit.getAlgorithm());
        result.put("totalPulls", bandit.getTotalPulls());
        result.put("arms", armData);
        return result;
    }

    public List<Bandit> getAllBandits() {
        return new ArrayList<>(bandits.values());
    }

    private Bandit getBandit(String id) {
        Bandit bandit = bandits.get(id);
        if (bandit == null) throw new NoSuchElementException("Bandit not found: " + id);
        return bandit;
    }

    private BanditAlgorithm getAlgorithm(String name) {
        return switch (name.toUpperCase()) {
            case "THOMPSON_SAMPLING" -> thompsonSampling;
            case "UCB" -> ucbAlgorithm;
            case "EPSILON_GREEDY" -> epsilonGreedy;
            default -> throw new IllegalArgumentException("Unknown algorithm: " + name);
        };
    }
}
