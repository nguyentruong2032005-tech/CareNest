package com.carenest.common.entity;

import java.io.Serializable;

/**
 * Entity mapped to table {@code SystemRules}.
 */
public class SystemRule implements Serializable {

    private static final long serialVersionUID = 1L;

    private int ruleId;
    private String ruleKey;
    private String ruleValue;
    private String description;

    public SystemRule() {
    }

    public SystemRule(int ruleId, String ruleKey, String ruleValue, String description) {
        this.ruleId = ruleId;
        this.ruleKey = ruleKey;
        this.ruleValue = ruleValue;
        this.description = description;
    }

    public int getRuleId() {
        return ruleId;
    }

    public void setRuleId(int ruleId) {
        this.ruleId = ruleId;
    }

    public String getRuleKey() {
        return ruleKey;
    }

    public void setRuleKey(String ruleKey) {
        this.ruleKey = ruleKey;
    }

    public String getRuleValue() {
        return ruleValue;
    }

    public void setRuleValue(String ruleValue) {
        this.ruleValue = ruleValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
