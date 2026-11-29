package com.studentmanagement.module.Grade.service;

import com.studentmanagement.module.Grade.model.Grade;
import com.studentmanagement.module.Grade.repository.IGradeRepository;
import com.studentmanagement.module.Grade.validation.GradeValidator;
import com.studentmanagement.module.Student.validation.StudentValidator;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class GradeService {
    private final IGradeRepository repository;

    public GradeService(IGradeRepository repository) {
        this.repository = repository;
    }

    public Grade createGrade(Grade grade) {
        if (!GradeValidator.isValidGrade(grade)) throw new IllegalStateException("Thông tin không hợp lệ");
        if (repository.exitsByStudentIdAndSubject(grade.studentId(), grade.subjectCode()))
            throw new IllegalStateException("Trùng thông tin");
        if (!repository.save(grade)) throw new IllegalStateException("Không thể tạo sinh viên mới");
        return grade;
    }

    public Grade updateGrade(Grade grade) {
        if (!GradeValidator.isValidGrade(grade)) throw new IllegalStateException("Thông tin không hợp lệ");
        if (!repository.exitsByStudentIdAndSubject(grade.studentId(), grade.subjectCode()))
            throw new IllegalStateException("Không tìm thấy sinh viên cần sửa");
        return grade;
    }

    public Grade deleteGrade(Grade grade) {
        if (!GradeValidator.isValidGrade(grade)) throw new IllegalStateException("Thông tin không hợp lệ");
        if (!repository.exitsByStudentIdAndSubject(grade.studentId(), grade.subjectCode()))
            throw new IllegalStateException("Không tìm thấy sinh viên cần xóa");
        return grade;
    }

    public Optional<Grade> findGrade(String studentId, String subjectCode) {
        if (!GradeValidator.isValidSubjectCode(subjectCode) && !StudentValidator.isValidStudentId(studentId))
            throw new IllegalStateException("Không tìm thấy sinh viên hợp lệ");
        return Optional.of(repository.findByStudentAndSubject(studentId, subjectCode)).orElseThrow(() -> new NoSuchElementException("Không hợp lệ"));
    }

    public List<Grade> getGradesByStudent(String studentId) {
        return repository.findByStudentId(studentId);
    }

    public List<Grade> getGradesBySubject(String subjectCode) {
        return repository.findBySubject(subjectCode);
    }

    public List<Grade> getAllGrades() {
        return repository.findAll();
    }
}
