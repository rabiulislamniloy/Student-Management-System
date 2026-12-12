package com.university.cgpa.scholarship;


public class AdmissionWaiverPolicy extends ScholarshipPolicy {
    private final AdmissionWaiverTier tier;

    public AdmissionWaiverPolicy(AdmissionWaiverTier tier) {
        super("Admission Waiver (SSC/HSC)");
        this.tier = tier;
    }

    public AdmissionWaiverTier getTier() {
        return tier;
    }

    @Override
    public double evaluateWaiverPercentage(int semesterNumber, double previousSgpa) {
        if (tier == AdmissionWaiverTier.BELOW_475 || tier.getWaiverRate() <= 0.0) {
            return 0.0;
        }
        if (semesterNumber <= 1) {
            return tier.getWaiverRate();
        }
        return previousSgpa >= tier.getRequiredSgpa() ? tier.getWaiverRate() : 0.0;
    }

    @Override
    public String describeStatus(int semesterNumber, double previousSgpa) {
        if (tier == AdmissionWaiverTier.BELOW_475 || tier.getWaiverRate() <= 0.0) {
            return "Not Eligible (0%)";
        }
        if (semesterNumber <= 1) {
            return String.format("Active (%.0f%% - Admission Entry)", tier.getWaiverRate());
        }
        if (previousSgpa >= tier.getRequiredSgpa()) {
            return String.format(
                "Active (%.0f%% - Prev SGPA %.2f >= %.2f)",
                tier.getWaiverRate(),
                previousSgpa,
                tier.getRequiredSgpa()
            );
        }
        return String.format(
            "Suspended (Prev SGPA %.2f < %.2f)",
            previousSgpa,
            tier.getRequiredSgpa()
        );
    }
}
