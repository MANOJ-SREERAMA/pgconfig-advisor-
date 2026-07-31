package com.pgadvisor.model;

public class ValidationResult {
    private String parameter;
    private String message;
    private Severity severity;
    private RiskLevel riskLevel;

    public ValidationResult() {
    }

    public ValidationResult(String parameter, String message, Severity severity, RiskLevel riskLevel) {
        this.parameter = parameter;
        this.message = message;
        this.severity = severity;
        this.riskLevel = riskLevel;
    }

    public static ValidationResult of(String parameter, String message, Severity severity, RiskLevel riskLevel) {
        return new ValidationResult(parameter, message, severity, riskLevel);
    }

    public String getParameter() { return parameter; }
    public void setParameter(String parameter) { this.parameter = parameter; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
}
