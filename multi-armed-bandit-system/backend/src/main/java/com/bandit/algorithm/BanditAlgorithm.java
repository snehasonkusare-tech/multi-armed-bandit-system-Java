package com.bandit.algorithm;

import com.bandit.model.Bandit;

public interface BanditAlgorithm {
    String selectArm(Bandit bandit);
    String getName();
}
