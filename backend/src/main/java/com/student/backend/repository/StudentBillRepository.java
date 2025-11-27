package com.student.backend.repository;

import com.student.backend.entity.StudentBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentBillRepository extends JpaRepository<StudentBill, Long> {

    // list all student_bill assignments for a student
    List<StudentBill> findByStudentId(Long studentId);

    // optional helper if you need it
    StudentBill findByStudentIdAndBillId(Long studentId, Long billId);
}
