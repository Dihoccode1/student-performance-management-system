package com.studentmanagement.module.Grade.repository;

import com.studentmanagement.module.Grade.model.Grade;
import com.studentmanagement.shared.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GradeRepository implements IGradeRepository {
    private static final String SAVE_SQL = """
            INSERT INTO grades (student_id, subject_code, score)
            VALUES (?, ?, ?)
            """;
    private static final String UPDATE_SQL = """
            UPDATE grades
            SET score = ?
            WHERE student_id = ? AND subject_code = ?
            """;
    private static final String FIND_BY_STUDENT_AND_SUBJECT_SQL = """
            SELECT student_id, subject_code, score
            FROM grades
            WHERE student_id = ? AND subject_code = ?
            """;
    private static final String FIND_BY_STUDENT_ID_SQL = """
            SELECT student_id, subject_code, score
            FROM grades
            WHERE student_id = ?
            """;
    private static final String FIND_BY_SUBJECT_CODE_SQL = """
            SELECT student_id, subject_code, score
            FROM grades
            WHERE subject_code = ?
            """;
    private static final String FIND_ALL_SQL = """
            SELECT student_id, subject_code, score
            FROM grades
            """;
    private static final String DELETE_SQL = """
            DELETE FROM grades
            WHERE student_id = ? AND subject_code = ?
            """;
    private static final String EXITS_BY_STUDENT_ID_AND_AND_SUBJECT_CODE = """
            SELECT 1 
            FROM grades;
            WHERE student_id = ?
            AND subject_code = ?
            """;

    private Grade mapRow(ResultSet resultSet) throws SQLException {
        return new Grade(
                resultSet.getString("student_id"),
                resultSet.getString("subject_code"),
                resultSet.getBigDecimal("score")
        );
    }

    @Override
    public boolean save(Grade grade) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SAVE_SQL)) {

            preparedStatement.setString(1, grade.studentId());
            preparedStatement.setString(2, grade.subjectCode());
            preparedStatement.setBigDecimal(3, grade.score());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save grade: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Grade grade) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_SQL)) {

            preparedStatement.setBigDecimal(1, grade.score());
            preparedStatement.setString(2, grade.studentId());
            preparedStatement.setString(3, grade.subjectCode());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update grade: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Grade> findByStudentAndSubject(String studentId, String subjectCode) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_STUDENT_AND_SUBJECT_SQL)) {

            preparedStatement.setString(1, studentId);
            preparedStatement.setString(2, subjectCode);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find grade: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Grade> findByStudentId(String studentId) {
        List<Grade> grades = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_STUDENT_ID_SQL)) {

            preparedStatement.setString(1, studentId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    grades.add(mapRow(resultSet));
                }
                return grades;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find grades by studentId: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Grade> findBySubject(String subjectCode) {
        List<Grade> grades = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_SUBJECT_CODE_SQL)) {

            preparedStatement.setString(1, subjectCode);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    grades.add(mapRow(resultSet));
                }
                return grades;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find grades by subjectCode: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Grade> findAll() {
        List<Grade> grades = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                grades.add(mapRow(resultSet));
            }
            return grades;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all grades: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(String studentId, String subjectCode) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_SQL)) {

            preparedStatement.setString(1, studentId);
            preparedStatement.setString(2, subjectCode);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete grade: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean exitsByStudentIdAndSubject(String studentId, String subjectCode) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(EXITS_BY_STUDENT_ID_AND_AND_SUBJECT_CODE)) {
            preparedStatement.setString(1, studentId);
            preparedStatement.setString(2, subjectCode);
            int rowAffected = preparedStatement.executeUpdate();
            return rowAffected > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể tìm thấy " + e.getMessage());
        }
    }
}