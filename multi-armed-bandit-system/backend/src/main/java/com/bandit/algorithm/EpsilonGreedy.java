package com.bandit.algorithm;

import com.bandit.model.Bandit;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Epsilon-Greedy Algorithm
 *
 * With probability epsilon: explore a random arm
 * With probability (1 - epsilon): exploit the best known arm
 *
 * Simple and effective baseline. Used for regret comparison
 * against Thompson Sampling and UCB.
 *
 * Default epsilon = 0.1 (10% exploration rate)
 */
@Component
public class EpsilonGreedy implements BanditAlgorithm {

    private static final double EPSILON = 0.1;
    private final Random random = new Random();

    @Override
    public String selectArm(Bandit bandit) {
        List<String> arms = bandit.getArms();

        // Explore: pick a random arm
        if (random.nextDouble() < EPSILON) {
            return arms.get(random.nextInt(arms.size()));
        }

        // Exploit: pick the arm with the highest win rate
        String bestArm = null;
        double bestRate = Double.NEGATIVE_INFINITY;

        for (Map.Entry<String, Bandit.ArmStats> entry : bandit.getArmStats().entrySet()) {
            if (entry.getValue().getWinRate() > bestRate) {
                bestRate = entry.getValue().getWinRate();
                bestArm = entry.getKey();
            }
        }

        // Fallback: if all arms unpulled, pick randomly
        return bestArm != null ? bestArm : arms.get(random.nextInt(arms.size()));
    }

    @Override
    public String getName() {
        return "EPSILON_GREEDY";
    }
}
