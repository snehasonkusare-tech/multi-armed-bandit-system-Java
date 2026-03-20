package com.bandit.algorithm;

import com.bandit.model.Bandit;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Upper Confidence Bound (UCB1) Algorithm
 *
 * Selects the arm with the highest upper confidence bound:
 *   UCB(arm) = mean_reward + sqrt(2 * ln(total_pulls) / arm_pulls)
 *
 * The confidence term decreases as an arm is pulled more,
 * naturally shifting focus to exploitation over time.
 * Unvisited arms are always prioritized (infinite UCB score).
 */
@Component
public class UCBAlgorithm implements BanditAlgorithm {

    @Override
    public String selectArm(Bandit bandit) {
        String bestArm = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        int totalPulls = bandit.getTotalPulls();

        for (Map.Entry<String, Bandit.ArmStats> entry : bandit.getArmStats().entrySet()) {
            String arm = entry.getKey();
            Bandit.ArmStats stats = entry.getValue();

            double score;

            if (stats.getPulls() == 0) {
                // Always explore arms that have never been pulled
                score = Double.MAX_VALUE;
            } else {
                double exploitation = stats.getWinRate();
                double exploration = Math.sqrt(2.0 * Math.log(totalPulls + 1) / stats.getPulls());
                score = exploitation + exploration;
            }

            if (score > bestScore) {
                bestScore = score;
                bestArm = arm;
            }
        }

        return bestArm;
    }

    @Override
    public String getName() {
        return "UCB";
    }
}
