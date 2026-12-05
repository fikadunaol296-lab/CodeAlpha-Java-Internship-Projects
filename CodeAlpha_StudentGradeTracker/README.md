# CodeAlpha_StudentGradeTracker

Console-based Java program to manage student grades (CodeAlpha Java Internship, Task 1).

## Features
- Add and remove students, add any number of grades (0-100) per student
- Average, highest and lowest score per student, with a letter grade
- Class average is the average of all grades entered (every grade counts equally)
- Summary report for the whole class: class average, top and lowest student
- Data stored in `ArrayList`s and saved to `students.txt` on exit

## Run
Requires JDK 17 or newer.

```bash
mkdir out
javac -d out src/*.java
java -cp out GradeTracker
```

## Run checks

```powershell
$files = Get-ChildItem src\*.java, tests\*.java | ForEach-Object FullName
New-Item -ItemType Directory -Force out | Out-Null
javac -d out $files
java -ea -cp out StudentTest
```

## Files
| File | Purpose |
|------|---------|
| `src/Student.java` | Student model: grades list, statistics, file (de)serialisation |
| `src/GradeTracker.java` | Menu, input handling, summary report, load/save |
