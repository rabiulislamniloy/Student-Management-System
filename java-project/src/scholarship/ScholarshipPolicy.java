package com.university.cgpa.scholarship;

/**
 * Abstract Scholarship Policy contract.
 * Demonstrates Abstraction and Polymorphism across scholarship types.
 */
public abstract class ScholarshipPolicy {
    private final String policyName;

    protected ScholarshipPolicy(String policyName) {
        this.policyName = policyName;
    }

    public String getPolicyName() {
        return policyName;
    }

    /**
     * Evaluates the waiver percentage (0 to 75) applicable for a given semester.
     *
     * @param semesterNumber  Current semester index (1..12)
     * @param previousSgpa    SGPA from semesterNumber - 1 (or 0.0 for semester 1)
     * @return Waiver percentage (e.g., 75.0, 50.0, 30.0, 0.0)
     */
    public abstract double evaluateWaiverPercentage(int semesterNumber, double previousSgpa);

    public abstract String describeStatus(int semesterNumber, double previousSgpa);
}
