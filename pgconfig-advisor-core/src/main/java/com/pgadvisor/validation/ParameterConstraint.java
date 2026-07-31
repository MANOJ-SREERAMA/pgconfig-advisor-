package com.pgadvisor.validation;

import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.ValidationResult;
import com.pgadvisor.util.VersionComparator;
import java.util.Set;

public class ParameterConstraint {
    private final String parameter;
    private final Double minimum;
    private final Double maximum;
    private final Set<String> allowedValues;
    private final String minimumVersion;

    public ParameterConstraint(String parameter, Double minimum, Double maximum, Set<String> allowedValues, String minimumVersion) {
        this.parameter = parameter;
        this.minimum = minimum;
        this.maximum = maximum;
        this.allowedValues = allowedValues;
        this.minimumVersion = minimumVersion;
    }

    public ValidationResult validate(String value, String postgresVersion) {
        if (minimumVersion != null && !new VersionComparator().isAtLeast(postgresVersion, minimumVersion)) {
            return ValidationResult.of(parameter, "requires PostgreSQL " + minimumVersion + " or later", Severity.ERROR, RiskLevel.HIGH);
        }
        if (allowedValues != null && !allowedValues.isEmpty() && !allowedValues.contains(value)) {
            return ValidationResult.of(parameter, "must be one of " + allowedValues, Severity.ERROR, RiskLevel.MEDIUM);
        }
        if (minimum != null || maximum != null) {
            double numericValue = Double.parseDouble(value.replaceAll("[^0-9.-]", ""));
            if (minimum != null && numericValue < minimum) {
                return ValidationResult.of(parameter, "must be >= " + minimum, Severity.ERROR, RiskLevel.MEDIUM);
            }
            if (maximum != null && numericValue > maximum) {
                return ValidationResult.of(parameter, "must be <= " + maximum, Severity.ERROR, RiskLevel.MEDIUM);
            }
        }
        return null;
    }
}
