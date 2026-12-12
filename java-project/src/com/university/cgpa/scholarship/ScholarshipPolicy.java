package com.university.cgpa.scholarship;

public abstract class ScholarshipPolicy {
    private final String policyName;
    protected ScholarshipPolicy(String policyName) {
        this.policyName = policyName;
    }
    public String getPolicyName() {
        return policyName;
    }
    public abstract double evaluateWaiverPercentage(int semesterNumber, double previousSgpa);
    public abstract String describeStatus(int semesterNumber, double previousSgpa);
}
