# Student CGPA and Scholarship Management System (Java + Pure HTML & CSS)

## Architecture
- **Backend**: 100% Java (JDK 11+ standard library `com.sun.net.httpserver.HttpServer`, zero external JARs).
- **Frontend**: 100% Pure HTML5 + CSS3 (zero JavaScript).

## OOP Concepts Implemented
1. **Encapsulation**: `private` fields with validated getters/setters in `Student`, `Semester`, `Course`.
2. **Abstraction**: Abstract classes `Course` and `ScholarshipPolicy`.
3. **Inheritance**: `CoreCourse`, `LabCourse`, `GdeCourse` extend `Course`; `AdmissionWaiverPolicy` and `SemesterResultScholarshipPolicy` extend `ScholarshipPolicy`.
4. **Polymorphism**: Overridden `getCredit()`, `getTuitionPerCredit()`, `evaluateWaiverPercentage(...)` + overloaded `Semester.addCourse(...)`.
5. **Exception Handling**: Custom `InvalidAcademicDataException` with `try / catch / finally` blocks in `StudentManagementService` and `AcademicHttpServer`.
6. **Collections**: `ArrayList<Student>`, `ArrayList<Semester>`, and `ArrayList<Course>`.

## Compile & Run (Local JDK 11+)
```bash
cd java-project
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.university.cgpa.web.AcademicHttpServer
```
Then open `http://localhost:8080` in any browser.
