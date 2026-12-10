package com.university.cgpa.scholarship;

/**
 * SSC & HSC Admission Waiver tiers matching institutional policy.
 */
public enum AdmissionWaiverTier {
    GOLDEN_BOTH("Golden GPA-5 both in SSC and in HSC", 75.0, 3.50),
    GOLDEN_HSC("Golden GPA-5 in HSC", 50.0, 3.25),
    GPA5_BOTH("GPA-5 both in SSC and in HSC", 35.0, 3.25),
    GPA5_HSC("GPA-5 in HSC", 25.0, 3.00),
    HSC_490_499("4.90-4.99 in HSC", 20.0, 3.00),
    HSC_475_489("4.75-4.89 in HSC", 10.0, 3.00),
    BELOW_475("Below 4.75 in HSC", 0.0, 0.00);

    private final String label;
    private final double waiverRate;
    private final double requiredSgpa;

    AdmissionWaiverTier(String label, double waiverRate, double requiredSgpa) {
        this.label = label;
        this.waiverRate = waiverRate;
        this.requiredSgpa = requiredSgpa;
    }

    public String getLabel() {
        return label;
    }

    public double getWaiverRate() {
        return waiverRate;
    }

    public double getRequiredSgpa() {
        return requiredSgpa;
    }
}
