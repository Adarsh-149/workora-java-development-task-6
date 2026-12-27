// StudentDao.java: every query on the students table. DAO stands for data access object: the one class
// that talks to the table, so that the rest of the program never writes SQL.
//
// Every query is a PreparedStatement with a ? for each value, and the values are set apart from the SQL,
// never glued into its text. The driver sends them separately, so a name such as  x' OR '1'='1  is only
// ever a name and cannot change the query. Every PreparedStatement and ResultSet is opened in a
// try-with-resources, which closes it when the block ends, even when an exception leaves the block early.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    // The columns, in the order read takes them: fixed text in the program, never something a person typed
    static final String COLUMNS = "id, roll_no, full_name, course, study_year, email, cgpa";

    private final Connection connection;

    public StudentDao(Connection connection) {
        this.connection = connection;
    }

    // Every student, by roll number.
    public List<Student> all() throws SQLException {
        List <Student> students = new ArrayList<>();
        String query = "SELECT " + COLUMNS + " FROM students ORDER BY roll_no";

        try (PreparedStatement pstmt = connection.prepareStatement(query);
                ResultSet rows = pstmt.executeQuery()){

            while (rows.next()){
                students.add(read(rows));
            }
        }

        return students;
    }

    // The row the ResultSet is on, as a Student.
    static Student read(ResultSet row) throws SQLException {
        return new Student(
            row.getInt("id"), 
            row.getString("roll_no"), 
            row.getString("full_name"), 
            row.getString("course"), 
            row.getInt("study_year"), 
            row.getString("email"), 
            row.getDouble("cgpa")
        );
    }

    // The student with this roll number, or null when there is none.
    public Student find(String rollNo) throws SQLException {
        String query = "SELECT " + COLUMNS + " FROM students WHERE roll_no = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setString(1, rollNo);
            try (ResultSet rows = pstmt.executeQuery()){
                if (rows.next()){
                    return read(rows);
                }
                return null;
            }
        }
    }

    // The students whose name has part in it, by name: "reddy" finds Aarav Reddy and Ishaan Reddy.
    public List<Student> search(String part) throws SQLException {
        List<Student> matchStudents = new ArrayList<>();
        String query = "SELECT " + COLUMNS + " FROM students WHERE full_name LIKE ? ORDER BY full_name";

        try (PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setString(1, "%" + part + "%");
            try (ResultSet rows = pstmt.executeQuery()){
                while (rows.next()) {
                    matchStudents.add(read(rows));
                }
            }
        }
        return matchStudents;
    }

    // Adds a student (its id is not used), and gives back the number the database gave the new row.
    public int add(Student student) throws SQLException {
        String query = "INSERT INTO students (roll_no, full_name, course, study_year, email, cgpa) " + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, student.rollNo());
            pstmt.setString(2, student.fullName());
            pstmt.setString(3, student.course());
            pstmt.setInt(4, student.studyYear());
            pstmt.setString(5, student.email());
            pstmt.setDouble(6, student.cgpa());
            pstmt.executeUpdate();
        }

        return find(student.rollNo()).id();
    }

    // Saves a student's name, course, year, email and CGPA, found by its roll number. Gives back false when
    // no student has that roll number.
    public boolean update(Student student) throws SQLException {
        String query = "UPDATE students SET full_name = ?, course = ?, study_year = ?, email = ?, cgpa = ? " + "WHERE roll_no = ?";

        int isUpdated;

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, student.fullName());
            pstmt.setString(2, student.course());
            pstmt.setInt(3, student.studyYear());
            pstmt.setString(4, student.email());
            pstmt.setDouble(5, student.cgpa());
            pstmt.setString(6, student.rollNo());

            isUpdated = pstmt.executeUpdate();
        }

        return isUpdated == 1;
    }

    // Takes the student with this roll number out of the table. Gives back false when there is none.
    public boolean delete(String rollNo) throws SQLException {
        String query = "DELETE FROM students WHERE roll_no = ?";

        int isUpdated;

        try (PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setString(1, rollNo);
            isUpdated = pstmt.executeUpdate();
        }

        return isUpdated == 1;
    }
}
