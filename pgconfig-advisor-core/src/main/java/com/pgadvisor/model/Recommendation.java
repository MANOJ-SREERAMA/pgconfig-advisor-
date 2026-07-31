package com.pgadvisor.model;

public class Recommendation {
    private String parameter;
    private String value;
    private String reason;
    private Severity severity;
    private RiskLevel riskLevel;
    private String advisor;

    public Recommendation() {
    }

    public Recommendation(String parameter, String value, String reason, Severity severity, RiskLevel riskLevel, String advisor) {
        this.parameter = parameter;
        this.value = value;
        this.reason = reason;
        this.severity = severity;
        this.riskLevel = riskLevel;
        this.advisor = advisor;
    }

    public static Recommendation of(String parameter, String value, String reason, Severity severity, RiskLevel riskLevel, String advisor) {
        return new Recommendation(parameter, value, reason, severity, riskLevel, advisor);
    }

    public String getParameter() { return parameter; }
    public void setParameter(String parameter) { this.parameter = parameter; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getAdvisor() { return advisor; }
    public void setAdvisor(String advisor) { this.advisor = advisor; }
}
