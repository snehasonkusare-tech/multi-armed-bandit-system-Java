package com.bandit.controller;

import com.bandit.model.Bandit;
import com.bandit.service.BanditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * BanditController
 *
 * REST API endpoints for the Multi-Armed Bandit system.
 *
 * Endpoints:
 *   POST   /api/bandit/create              - Create a new bandit
 *   POST   /api/bandit/{id}/select         - Select an arm (explore/exploit)
 *   POST   /api/bandit/{id}/reward         - Record a reward (feedback loop)
 *   GET    /api/bandit/{id}/stats          - Get per-arm stats
 *   GET    /api/bandit/all                 - List all bandits
 */
@RestController
@RequestMapping("/api/bandit")
public class BanditController {

    private final BanditService banditService;

    public BanditController(BanditService banditService) {
        this.banditService = banditService;
    }

    /**
     * Create a new bandit instance.
     *
     * Request body:
     * {
     *   "name": "ad-campaign-1",
     *   "arms": ["ad_A", "ad_B", "ad_C"],
     *   "algorithm": "THOMPSON_SAMPLING"  // or UCB, EPSILON_GREEDY
     * }
     */
    @PostMapping("/create")
    public ResponseEntity<Bandit> createBandit(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        List<String> arms = (List<String>) body.get("arms");
        String algorithm = (String) body.getOrDefault("algorithm", "THOMPSON_SAMPLING");
        Bandit bandit = banditService.createBandit(name, arms, algorithm);
        return ResponseEntity.ok(bandit);
    }

    /**
     * Select an arm using the configured algorithm.
     * Returns the chosen arm name.
     */
    @PostMapping("/{id}/select")
    public ResponseEntity<Map<String, String>> selectArm(@PathVariable String id) {
        String selectedArm = banditService.selectArm(id);
        return ResponseEntity.ok(Map.of("selectedArm", selectedArm));
    }

    /**
     * Record a reward for a given arm (feedback loop).
     *
     * Request body:
     * {
     *   "arm": "ad_B",
     *   "reward": 1   // 1 = success (click), 0 = failure (no click)
     * }
     */
    @PostMapping("/{id}/reward")
    public ResponseEntity<Map<String, String>> recordReward(
            @PathVariable String id,
            @RequestBody Map<String, Object> body) {
        String arm = (String) body.get("arm");
        int reward = (int) body.get("reward");
        banditService.recordReward(id, arm, reward);
        return ResponseEntity.ok(Map.of("status", "reward recorded", "arm", arm, "reward", String.valueOf(reward)));
    }

    /**
     * Get per-arm statistics: pulls, wins, win rate, total pulls.
     */
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable String id) {
        return ResponseEntity.ok(banditService.getStats(id));
    }

    /**
     * List all active bandit instances.
     */
    @GetMapping("/all")
    public ResponseEntity<List<Bandit>> getAllBandits() {
        return ResponseEntity.ok(banditService.getAllBandits());
    }
}
