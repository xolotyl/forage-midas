package com.jpmc.midascore.model;

import com.jpmc.midascore.enums.RiskCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskScore {
    private double score;
    private RiskCategory category;
    private double defaultProbability;
    private boolean approved;

    public RiskScore(double score, double defaultProbability) {
        this.score = score;
        this.defaultProbability = defaultProbability;
        this.category = RiskCategory.fromScore(score);
        this.approved = score < 50;
    }
}
