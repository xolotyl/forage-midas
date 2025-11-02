package com.jpmc.midascore.enums;

public enum RiskCategory {
    LOW(0, 25, "Low Risk - Excellent creditworthiness"),
    MEDIUM(25, 50, "Medium Risk - Good creditworthiness with minor concerns"),
    HIGH(50, 75, "High Risk - Significant credit concerns"),
    VERY_HIGH(75, 100, "Very High Risk - Poor creditworthiness");

    private final int minScore;
    private final int maxScore;
    private final String description;

    RiskCategory(int minScore, int maxScore, String description) {
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.description = description;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public String getDescription() {
        return description;
    }

    public static RiskCategory fromScore(double score) {
        if (score < 25) return LOW;
        if (score < 50) return MEDIUM;
        if (score < 75) return HIGH;
        return VERY_HIGH;
    }
}
