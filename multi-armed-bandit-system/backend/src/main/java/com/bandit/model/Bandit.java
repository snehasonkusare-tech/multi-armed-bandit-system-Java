package com.bandit.model;

import java.util.*;

public class Bandit {

    private String id;
    private String name;
    private List<String> arms;
    private String algorithm; // THOMPSON_SAMPLING, UCB, EPSILON_GREEDY
    private Map<String, ArmStats> armStats;
    private int totalPulls;

    public Bandit(String name, List<String> arms, String algorithm) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.arms = arms;
        this.algorithm = algorithm;
        this.totalPulls = 0;
        this.armStats = new HashMap<>();
        for (String arm : arms) {
            armStats.put(arm, new ArmStats());
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public List<String> getArms() { return arms; }
    public String getAlgorithm() { return algorithm; }
    public Map<String, ArmStats> getArmStats() { return armStats; }
    public int getTotalPulls() { return totalPulls; }
    public void incrementTotalPulls() { this.totalPulls++; }

    /**
     * Inner class representing per-arm statistics.
     * Tracks wins, losses, and pull count for reward estimation.
     */
    public static class ArmStats {
        private int pulls = 0;
        private int wins = 0;

        public void recordReward(int reward) {
            pulls++;
            wins += reward;
        }

        public int getPulls() { return pulls; }
        public int getWins() { return wins; }
        public double getWinRate() {
            return pulls == 0 ? 0.0 : (double) wins / pulls;
        }
        public int getLosses() { return pulls - wins; }
    }
}
