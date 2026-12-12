package com.university.cgpa.scholarship;

public class SemesterResultScholarshipPolicy extends ScholarshipPolicy {

    public SemesterResultScholarshipPolicy() {
        super("Semester Result Scholarship");
    }

    @Override
    public double evaluateWaiverPercentage(int semesterNumber, double previousSgpa) {
        if (semesterNumber <= 1) {
            return 0.0;
        }
        double rounded = Math.round(previousSgpa * 100.0) / 100.0;
        if (rounded >= 4.00) {
            return 50.0;
        }
        if (rounded >= 3.90) {
            return 30.0;
        }
        if (rounded >= 3.85) {
            return 20.0;
        }
        if (rounded >= 3.80) {
            return 10.0;
        }
        return 0.0;
    }

    @Override
    public String describeStatus(int semesterNumber, double previousSgpa) {
        if (semesterNumber <= 1) {
            return "N/A in Semester 1 (0%)";
        }
        double rate = evaluateWaiverPercentage(semesterNumber, previousSgpa);
        if (rate <= 0.0) {
            return String.format("Not Qualified (Prev SGPA %.2f < 3.80)", previousSgpa);
        }
        return String.format("Qualified (%.0f%% - Prev SGPA %.2f)", rate, previousSgpa);
    }
}
