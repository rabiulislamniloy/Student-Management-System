package com.university.cgpa.service;

import com.university.cgpa.exception.InvalidAcademicDataException;
import com.university.cgpa.model.Semester;
import com.university.cgpa.model.Student;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores the official Semester 1 to Semester 8 course curriculum
 * (Course Code, Course Name, and Credit) without pre-filled student or grade data.
 */
public final class CurriculumCatalog {
    public static final class CourseTemplate {
        private final int semesterNumber;
        private final String code;
        private final String title;
        private final double credit;
        private final String type;

        public CourseTemplate(int semesterNumber, String code, String title, double credit, String type) {
            this.semesterNumber = semesterNumber;
            this.code = code;
            this.title = title;
            this.credit = credit;
            this.type = type;
        }

        public int getSemesterNumber() { return semesterNumber; }
        public String getCode() { return code; }
        public String getTitle() { return title; }
        public double getCredit() { return credit; }
        public String getType() { return type; }
    }

    private static final ArrayList<CourseTemplate> TEMPLATES = new ArrayList<>();

    static {
        // Semester 1 (12 Credits)
        add(1, "ENG101", "Basic Functional English and English Spoken", 3.0, "GDE");
        add(1, "MAT101", "Mathematics - I", 3.0, "GDE");
        add(1, "CSE112", "Computer Fundamentals", 3.0, "CORE");
        add(1, "CSE115", "Introduction to Biology and Chemistry for Computation", 3.0, "CORE");

        // Semester 2 (13.5 Credits)
        add(2, "ENG102", "Writing and Comprehension", 3.0, "GDE");
        add(2, "MAT102", "Mathematics-II: Calculus, Complex Variables and Linear Algebra", 3.0, "GDE");
        add(2, "PHY101", "Physics - I", 3.0, "GDE");
        add(2, "CSE113", "Programming and Problem Solving", 3.0, "CORE");
        add(2, "CSE114", "Programming and Problem-Solving Lab", 1.5, "LAB");

        // Semester 3 (13.5 Credits)
        add(3, "PHY102", "Physics - II", 3.0, "GDE");
        add(3, "PHY103", "Physics - II Lab", 1.5, "LAB");
        add(3, "CSE121", "Electrical Circuits", 3.0, "CORE");
        add(3, "CSE122", "Electrical Circuits Lab", 1.5, "LAB");
        add(3, "CSE123", "Data Structure", 3.0, "CORE");
        add(3, "CSE124", "Data Structure Lab", 1.5, "LAB");

        // Semester 4 (13.5 Credits)
        add(4, "MAT211", "Engineering Mathematics", 3.0, "GDE");
        add(4, "CSE212", "Discrete Mathematics", 3.0, "CORE");
        add(4, "CSE213", "Algorithms", 3.0, "CORE");
        add(4, "CSE214", "Algorithms Lab", 1.5, "LAB");
        add(4, "BNS101", "Bangladesh Studies (History of Independence and Contemporary Issues)", 3.0, "GDE");

        // Semester 5 (12 Credits)
        add(5, "AOL101", "Art of Living", 3.0, "GDE");
        add(5, "CSE221", "Object Oriented Programming", 3.0, "CORE");
        add(5, "CSE222", "Object Oriented Programming Lab", 1.5, "LAB");
        add(5, "CSE215", "Electronic Devices and Circuits", 3.0, "CORE");
        add(5, "CSE216", "Electronic Devices and Circuits Lab", 1.5, "LAB");

        // Semester 6 (13.5 Credits)
        add(6, "CSE223", "Digital Logic Design", 3.0, "CORE");
        add(6, "CSE224", "Digital Logic Design Lab", 1.5, "LAB");
        add(6, "CSE225", "Data Communication", 3.0, "CORE");
        add(6, "CSE228", "Theory of Computation", 3.0, "CORE");
        add(6, "CSE227", "Systems Analysis and Design", 3.0, "CORE");

        // Semester 7 (13.5 Credits)
        add(7, "CSE315", "Software Engineering", 3.0, "CORE");
        add(7, "CSE317", "Microprocessor and Microcontrollers", 3.0, "CORE");
        add(7, "CSE321", "Computer Networks", 3.0, "CORE");
        add(7, "CSE322", "Computer Networks Lab", 1.5, "LAB");
        add(7, "ACT327", "Financial and Managerial Accounting", 3.0, "GDE");

        // Semester 8 (14.5 Credits)
        add(8, "CSE326", "Social and Professional Issues in Computing", 3.0, "CORE");
        add(8, "CSE316", "Artificial Intelligence", 3.0, "CORE");
        add(8, "CSE323", "Operating Systems", 3.0, "CORE");
        add(8, "CSE324", "Operating Systems Lab", 1.5, "LAB");
        add(8, "CSE328", "Introduction to Data Science", 3.0, "CORE");
        add(8, "CSE499", "FYDP (Title Defense)", 1.0, "CORE");
    }

    private CurriculumCatalog() {}

    private static void add(int sem, String code, String title, double credit, String type) {
        TEMPLATES.add(new CourseTemplate(sem, code, title, credit, type));
    }

    public static List<CourseTemplate> getAllTemplates() {
        return Collections.unmodifiableList(TEMPLATES);
    }

    public static void populateEightSemesters(Student student) throws InvalidAcademicDataException {
        for (int semNum = 1; semNum <= 8; semNum++) {
            Semester semester = student.getOrCreateSemester(semNum, "Semester " + semNum);
            for (CourseTemplate item : TEMPLATES) {
                if (item.getSemesterNumber() == semNum) {
                    Double customCredit = item.getType().equals("CORE") && item.getCredit() != 3.0
                        ? item.getCredit()
                        : null;
                    semester.addCourse(item.getType(), item.getCode(), item.getTitle(), null, customCredit);
                }
            }
        }
    }
}
