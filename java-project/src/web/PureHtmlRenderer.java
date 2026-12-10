package com.university.cgpa.web;

import com.university.cgpa.model.Course;
import com.university.cgpa.model.Semester;
import com.university.cgpa.model.Student;
import com.university.cgpa.scholarship.AdmissionWaiverTier;
import java.util.List;

/**
 * Generates Pure HTML5 + CSS3 responses on the Java server.
 * Zero JavaScript is emitted in the frontend markup.
 */
public final class PureHtmlRenderer {
    private PureHtmlRenderer() {}

    public static String renderDashboard(
            List<Student> students,
            Student activeStudent,
            String errorMessage,
            String successMessage) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n");
        html.append("  <meta charset=\"UTF-8\">\n");
        html.append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("  <title>Student CGPA &amp; Scholarship Management System</title>\n");
        html.append("  <link rel=\"stylesheet\" href=\"/styles.css\">\n");
        html.append("</head>\n<body>\n");

        html.append("<header class=\"topbar\">\n");
        html.append("  <div class=\"topbar-inner\">\n");
        html.append("    <h1 class=\"brand\">Academic Ledger</h1>\n");
        html.append("    <nav class=\"nav-links\">\n");
        html.append("      <a href=\"/\">Student Ledger</a>\n");
        html.append("      <a href=\"#register-student\">Register Student</a>\n");
        html.append("      <a href=\"#add-course\">Add Course</a>\n");
        html.append("      <a href=\"#policies\">Scholarship Policy</a>\n");
        html.append("    </nav>\n");
        html.append("  </div>\n</header>\n");

        html.append("<main class=\"container\">\n");
        if (errorMessage != null && !errorMessage.isEmpty()) {
            html.append("<div class=\"alert alert-error\">").append(escape(errorMessage)).append("</div>\n");
        }
        if (successMessage != null && !successMessage.isEmpty()) {
            html.append("<div class=\"alert alert-success\">").append(escape(successMessage)).append("</div>\n");
        }

        html.append("<section class=\"student-switcher\">\n  <h2>Students</h2>\n  <div class=\"student-tabs\">\n");
        if (students.isEmpty()) {
            html.append("    <p class=\"empty-note\">No students saved yet. Use the Register New Student form below to add a student.</p>\n");
        } else {
            for (Student s : students) {
                String activeClass = activeStudent != null && s.getStudentId().equals(activeStudent.getStudentId())
                    ? "tab active" : "tab";
                html.append("    <a class=\"").append(activeClass).append("\" href=\"/?studentId=")
                    .append(escape(s.getStudentId())).append("\">")
                    .append(escape(s.getStudentName())).append(" (").append(escape(s.getStudentId())).append(")</a>\n");
            }
        }
        html.append("  </div>\n</section>\n");

        if (activeStudent != null) {
            html.append("<section class=\"summary-grid\">\n");
            html.append("  <div class=\"stat-card\"><span class=\"stat-label\">Cumulative CGPA</span><strong class=\"stat-val\">")
                .append(String.format("%.2f", activeStudent.calculateCumulativeCgpa())).append("</strong></div>\n");
            html.append("  <div class=\"stat-card\"><span class=\"stat-label\">Total Credits</span><strong class=\"stat-val\">")
                .append(String.format("%.1f", activeStudent.calculateTotalCreditsCompleted())).append("</strong></div>\n");
            html.append("  <div class=\"stat-card\"><span class=\"stat-label\">Admission Waiver</span><strong class=\"stat-val\">")
                .append(String.format("%.0f%%", activeStudent.getAdmissionWaiverTier().getWaiverRate()))
                .append("</strong></div>\n");
            html.append("  <div class=\"stat-card\"><span class=\"stat-label\">12-Sem Total Payable</span><strong class=\"stat-val\">")
                .append(String.format("%,.0f BDT", activeStudent.calculateTotalPayableAllSemesters()))
                .append("</strong></div>\n");
            html.append("</section>\n");

            html.append("<section class=\"ledger-section\">\n<h2>12-Semester Progression</h2>\n");
            html.append("<table class=\"data-table\">\n<thead><tr>")
                .append("<th>Semester</th><th>Courses</th><th>Credits</th><th>SGPA</th>")
                .append("<th>Admission Waiver</th><th>Merit Scholarship</th><th>Applied %</th>")
                .append("<th>Gross Tuition</th><th>Net Tuition</th><th>Reg. Fee</th><th>Total Payable</th>")
                .append("</tr></thead>\n<tbody>\n");
            for (Semester sem : activeStudent.getSemesters()) {
                double applied = activeStudent.getEffectiveWaiverForSemester(sem.getSemesterNumber());
                html.append("<tr>")
                    .append("<td>Sem ").append(sem.getSemesterNumber()).append(" · ").append(escape(sem.getTermLabel())).append("</td>")
                    .append("<td class=\"num\">").append(sem.getCourses().size()).append("</td>")
                    .append("<td class=\"num\">").append(String.format("%.1f", sem.getTotalCredits())).append("</td>")
                    .append("<td class=\"num\">").append(sem.isGraded() ? String.format("%.2f", sem.getCalculatedSgpa()) : "—").append("</td>")
                    .append("<td>").append(escape(activeStudent.getAdmissionWaiverStatus(sem.getSemesterNumber()))).append("</td>")
                    .append("<td>").append(escape(activeStudent.getMeritScholarshipStatus(sem.getSemesterNumber()))).append("</td>")
                    .append("<td class=\"num\">").append(String.format("%.0f%%", applied)).append("</td>")
                    .append("<td class=\"num\">").append(String.format("%,.0f", sem.getGrossTuitionFee())).append("</td>")
                    .append("<td class=\"num\">").append(String.format("%,.0f", sem.calculateNetTuitionFee(applied))).append("</td>")
                    .append("<td class=\"num\">").append(String.format("%,.0f", Semester.REGISTRATION_FEE_BDT)).append("</td>")
                    .append("<td class=\"num\"><strong>").append(String.format("%,.0f", sem.calculateTotalPayable(applied))).append("</strong></td>")
                    .append("</tr>\n");
            }
            html.append("</tbody>\n</table>\n");

            for (Semester sem : activeStudent.getSemesters()) {
                html.append("<h3>Semester ").append(sem.getSemesterNumber()).append(" Courses</h3>\n");
                html.append("<table class=\"data-table compact\"><thead><tr>")
                    .append("<th>Code</th><th>Title</th><th>Type</th><th>Credit</th><th>Rate/Cr</th><th>Gross Tuition</th><th>GP</th>")
                    .append("</tr></thead><tbody>\n");
                for (Course c : sem.getCourses()) {
                    html.append("<tr>")
                        .append("<td>").append(escape(c.getCourseCode())).append("</td>")
                        .append("<td>").append(escape(c.getCourseTitle())).append("</td>")
                        .append("<td>").append(escape(c.getCourseType())).append("</td>")
                        .append("<td class=\"num\">").append(String.format("%.1f", c.getCredit())).append("</td>")
                        .append("<td class=\"num\">").append(String.format("%,.0f", c.getTuitionPerCredit())).append("</td>")
                        .append("<td class=\"num\">").append(String.format("%,.0f", c.calculateGrossTuition())).append("</td>")
                        .append("<td class=\"num\">").append(c.getGradePoint() == null ? "—" : String.format("%.2f", c.getGradePoint())).append("</td>")
                        .append("</tr>\n");
                }
                html.append("</tbody></table>\n");
            }
            html.append("</section>\n");
        }

        html.append("<section class=\"forms-grid\">\n");
        html.append("<form id=\"register-student\" class=\"panel\" method=\"POST\" action=\"/register-student\">\n");
        html.append("  <h3>Register New Student</h3>\n");
        html.append("  <label>Student ID <input type=\"text\" name=\"studentId\" required placeholder=\"231-115-099\"></label>\n");
        html.append("  <label>Full Name <input type=\"text\" name=\"studentName\" required placeholder=\"Student Name\"></label>\n");
        html.append("  <label>SSC &amp; HSC Result Tier <select name=\"tier\">\n");
        for (AdmissionWaiverTier tier : AdmissionWaiverTier.values()) {
            html.append("    <option value=\"").append(tier.name()).append("\">")
                .append(escape(tier.getLabel())).append(" (").append(String.format("%.0f%%", tier.getWaiverRate())).append(")</option>\n");
        }
        html.append("  </select></label>\n");
        html.append("  <button type=\"submit\">Save Student</button>\n");
        html.append("</form>\n");

        if (activeStudent != null) {
            html.append("<form id=\"add-course\" class=\"panel\" method=\"POST\" action=\"/add-course\">\n");
            html.append("  <h3>Add Course to ").append(escape(activeStudent.getStudentName())).append("</h3>\n");
            html.append("  <input type=\"hidden\" name=\"studentId\" value=\"").append(escape(activeStudent.getStudentId())).append("\">\n");
            html.append("  <label>Semester (1-12) <input type=\"number\" name=\"semesterNumber\" min=\"1\" max=\"12\" value=\"1\" required></label>\n");
            html.append("  <label>Term Label <input type=\"text\" name=\"termLabel\" placeholder=\"Spring 2025\"></label>\n");
            html.append("  <label>Course Type <select name=\"courseType\">")
                .append("<option value=\"CORE\">Core (3.0 Cr · 5,200 BDT/Cr)</option>")
                .append("<option value=\"LAB\">Lab (1.5 Cr · 5,800 BDT/Cr)</option>")
                .append("<option value=\"GDE\">GDE (3.0 Cr · 3,400 BDT/Cr)</option>")
                .append("</select></label>\n");
            html.append("  <label>Course Code <input type=\"text\" name=\"courseCode\" required placeholder=\"CSE301\"></label>\n");
            html.append("  <label>Course Title <input type=\"text\" name=\"courseTitle\" required placeholder=\"Algorithms\"></label>\n");
            html.append("  <label>Grade Point (0.00 - 4.00) <input type=\"number\" step=\"0.01\" min=\"0\" max=\"4\" name=\"gradePoint\" required value=\"3.75\"></label>\n");
            html.append("  <button type=\"submit\">Add Course &amp; Recalculate</button>\n");
            html.append("</form>\n");
        }
        html.append("</section>\n");
        html.append("</main>\n</body>\n</html>");
        return html.toString();
    }

    private static String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
}
