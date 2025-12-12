package com.shanwillslabbert.fraud_rules_engine.api;

import com.shanwillslabbert.fraud_rules_engine.domain.rules.Ruleset;
import com.shanwillslabbert.fraud_rules_engine.dto.RulesetView;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/rules")
public class AdminRuleController {

    private final List<Ruleset> rulesets;

    public AdminRuleController(List<Ruleset> rulesets) {
        this.rulesets = rulesets;
    }

    /**
     * Retrieves the configuration of all active rulesets and the rules contained within.
     * Required for auditability as per the brief.
     */
    @GetMapping("/rulesets")
    public List<RulesetView> getRulesets() {
        return rulesets.stream()
                .map(RulesetView::from)
                .toList();
    }
}
