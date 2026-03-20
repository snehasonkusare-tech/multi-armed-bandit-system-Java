package com.bandit.algorithm;

import com.bandit.model.Bandit;
import org.apache.commons.math3.distribution.BetaDistribution;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Thompson Sampling Algorithm
 *
 * Uses Bayesian inference with Beta distribution priors.
 * For each arm, samples from Beta(alpha, beta) where:
 *   alpha = wins + 1
 *   beta  = losses + 1
 *
 * The arm with the highest sampled value is selected.
 * This naturally balances exploration and exploitation.
 */
@Component
public class ThompsonSampling implements BanditAlgorithm {

    @Override
    public String selectArm(Bandit bandit) {
        String bestArm = null;
        double bestSample = Double.NEGATIVE_INFINITY;

        for (Map.Entry<String, Bandit.ArmStats> entry : bandit.getArmStats().entrySet()) {
            String arm = entry.getKey();
            Bandit.ArmStats stats = entry.getValue();

            // Alpha = successes + 1 (Bayesian prior: start at 1 to avoid Beta(0,0))
            double alpha = stats.getWins() + 1;
            // Beta = failures + 1
            double beta = stats.getLosses() + 1;

            // Sample from Beta distribution
            BetaDistribution betaDist = new BetaDistribution(alpha, beta);
            double sample = betaDist.sample();

            if (sample > bestSample) {
                bestSample = sample;
                bestArm = arm;
            }
        }

        return bestArm;
    }

    @Override
    public String getName() {
        return "THOMPSON_SAMPLING";
    }
}
