package com.student.backend.repository;

import com.student.backend.entity.StudentPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentPaymentRepository extends JpaRepository<StudentPayment, Long> {

    /**
     * Sum all payment amounts for a given student and bill.
     * IMPORTANT: this query does not filter by 'status' or other columns
     * because your DB previously showed those columns did not exist.
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM StudentPayment p WHERE p.student.id = :studentId AND p.bill.id = :billId")
    Double sumPaidByStudentForBill(@Param("studentId") Long studentId, @Param("billId") Long billId);
}
