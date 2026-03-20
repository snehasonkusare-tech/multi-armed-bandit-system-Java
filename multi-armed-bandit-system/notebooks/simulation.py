"""
Multi-Armed Bandit Simulation & Regret Analysis
================================================
Simulates Thompson Sampling, UCB, and Epsilon-Greedy
and plots cumulative regret over time.

Run: python notebooks/simulation.py
"""

import numpy as np
import matplotlib.pyplot as plt
from scipy.stats import beta

# ── Configuration ────────────────────────────────────────────────
N_ARMS = 5
TRUE_PROBS = [0.1, 0.25, 0.6, 0.35, 0.15]   # True win rates (arm 2 is best)
N_ROUNDS = 10_000
EPSILON = 0.1

assert len(TRUE_PROBS) == N_ARMS, "Must match N_ARMS"

# ── Simulation helpers ────────────────────────────────────────────

def pull(arm):
    """Simulate pulling an arm — returns 1 (win) or 0 (loss)."""
    return int(np.random.random() < TRUE_PROBS[arm])

def run_thompson_sampling(n_rounds):
    alpha = np.ones(N_ARMS)   # successes + 1
    beta_  = np.ones(N_ARMS)  # failures  + 1
    rewards, chosen = [], []

    for _ in range(n_rounds):
        samples = [np.random.beta(alpha[a], beta_[a]) for a in range(N_ARMS)]
        arm = np.argmax(samples)
        reward = pull(arm)
        alpha[arm] += reward
        beta_[arm]  += 1 - reward
        rewards.append(reward)
        chosen.append(arm)

    return rewards, chosen

def run_ucb(n_rounds):
    pulls_  = np.zeros(N_ARMS)
    wins_   = np.zeros(N_ARMS)
    rewards, chosen = [], []

    for t in range(1, n_rounds + 1):
        # Explore each arm once first
        if t <= N_ARMS:
            arm = t - 1
        else:
            ucb_scores = wins_ / (pulls_ + 1e-9) + np.sqrt(2 * np.log(t) / (pulls_ + 1e-9))
            arm = np.argmax(ucb_scores)

        reward = pull(arm)
        pulls_[arm] += 1
        wins_[arm]  += reward
        rewards.append(reward)
        chosen.append(arm)

    return rewards, chosen

def run_epsilon_greedy(n_rounds, epsilon=EPSILON):
    pulls_  = np.zeros(N_ARMS)
    wins_   = np.zeros(N_ARMS)
    rewards, chosen = [], []

    for _ in range(n_rounds):
        if np.random.random() < epsilon:
            arm = np.random.randint(N_ARMS)          # explore
        else:
            rates = wins_ / (pulls_ + 1e-9)
            arm = np.argmax(rates)                   # exploit

        reward = pull(arm)
        pulls_[arm] += 1
        wins_[arm]  += reward
        rewards.append(reward)
        chosen.append(arm)

    return rewards, chosen

# ── Run simulations ───────────────────────────────────────────────
np.random.seed(42)
optimal_reward = max(TRUE_PROBS)

ts_rewards,  ts_arms  = run_thompson_sampling(N_ROUNDS)
ucb_rewards, ucb_arms = run_ucb(N_ROUNDS)
eg_rewards,  eg_arms  = run_epsilon_greedy(N_ROUNDS)

def cumulative_regret(rewards):
    return np.cumsum(optimal_reward - np.array(rewards))

ts_regret  = cumulative_regret(ts_rewards)
ucb_regret = cumulative_regret(ucb_rewards)
eg_regret  = cumulative_regret(eg_rewards)

# ── Plot ──────────────────────────────────────────────────────────
fig, axes = plt.subplots(1, 2, figsize=(14, 5))
fig.suptitle("Multi-Armed Bandit: Algorithm Comparison", fontsize=14, fontweight="bold")

# Cumulative Regret
ax = axes[0]
ax.plot(ts_regret,  label="Thompson Sampling", color="#2196F3")
ax.plot(ucb_regret, label="UCB",               color="#4CAF50")
ax.plot(eg_regret,  label="Epsilon-Greedy",    color="#FF5722")
ax.set_title("Cumulative Regret Over Time")
ax.set_xlabel("Round")
ax.set_ylabel("Cumulative Regret")
ax.legend()
ax.grid(alpha=0.3)

# Arm Selection Frequency
ax = axes[1]
for rewards, arms, label, color in [
    (ts_rewards,  ts_arms,  "Thompson Sampling", "#2196F3"),
    (ucb_rewards, ucb_arms, "UCB",               "#4CAF50"),
    (eg_rewards,  eg_arms,  "Epsilon-Greedy",    "#FF5722"),
]:
    counts = [arms.count(a) / N_ROUNDS * 100 for a in range(N_ARMS)]
    ax.bar(
        [a + [-0.25, 0, 0.25][["Thompson Sampling","UCB","Epsilon-Greedy"].index(label)]
         for a in range(N_ARMS)],
        counts, width=0.25, label=label, color=color, alpha=0.8
    )

ax.set_title("Arm Selection Frequency (%)")
ax.set_xlabel("Arm")
ax.set_ylabel("% Selected")
ax.set_xticks(range(N_ARMS))
ax.set_xticklabels([f"Arm {i}\n(p={TRUE_PROBS[i]})" for i in range(N_ARMS)])
ax.legend()
ax.grid(alpha=0.3, axis="y")

plt.tight_layout()
plt.savefig("notebooks/regret_analysis.png", dpi=150)
plt.show()

# ── Summary ───────────────────────────────────────────────────────
print("\n=== Final Cumulative Regret ===")
print(f"Thompson Sampling : {ts_regret[-1]:.2f}")
print(f"UCB               : {ucb_regret[-1]:.2f}")
print(f"Epsilon-Greedy    : {eg_regret[-1]:.2f}")

print("\n=== Best Arm Selection Rate (Arm 2, p=0.60) ===")
print(f"Thompson Sampling : {ts_arms.count(2) / N_ROUNDS * 100:.1f}%")
print(f"UCB               : {ucb_arms.count(2) / N_ROUNDS * 100:.1f}%")
print(f"Epsilon-Greedy    : {eg_arms.count(2) / N_ROUNDS * 100:.1f}%")
