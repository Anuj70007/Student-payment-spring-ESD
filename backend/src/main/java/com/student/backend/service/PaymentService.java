package com.student.backend.service;

import com.student.backend.dto.AssignedBillDTO;
import com.student.backend.dto.PaymentDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service uses native SQL through EntityManager so it doesn't depend on
 * repository method names that may not exist in the project.
 *
 * It:
 * - lists assigned bills for a student
 * - inserts a payment row into student_payments (only columns we know exist)
 */
@Service
public class PaymentService {

    private final EntityManager em;

    public PaymentService(EntityManager em) {
        this.em = em;
    }

    /**
     * Get assigned bills for a student and compute totalPaid/outstanding/credit.
     * Uses native queries so it matches your current DB tables.
     */
    @Transactional
    public List<AssignedBillDTO> getAssignedBills(Long studentId) {
        // 1) Query student_bills rows for this student
        String sqlAssigned = "SELECT id AS assignment_id, bill_id FROM student_bills WHERE student_id = :studentId";
        Query q = em.createNativeQuery(sqlAssigned);
        q.setParameter("studentId", studentId);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();

        List<AssignedBillDTO> result = new ArrayList<>();

        for (Object rowObj : rows) {
            Object[] row = (Object[]) rowObj;
            Number assignmentIdNum = (Number) row[0];
            Number billIdNum = (Number) row[1];
            Long assignmentId = assignmentIdNum == null ? null : assignmentIdNum.longValue();
            Long billId = billIdNum == null ? null : billIdNum.longValue();

            // fetch bill details from bills table
            String sqlBill = "SELECT amount, description FROM bills WHERE id = :billId";
            Query qb = em.createNativeQuery(sqlBill);
            qb.setParameter("billId", billId);

            Object[] billRow;
            try {
                billRow = (Object[]) qb.getSingleResult();
            } catch (NoResultException nre) {
                // skip if bill missing
                continue;
            }

            Double amount = billRow[0] == null ? 0.0 : ((Number) billRow[0]).doubleValue();
            String description = billRow[1] == null ? null : billRow[1].toString();

            // compute totalPaid from student_payments (no status filter — matches your DB)
            String sqlPaid = "SELECT COALESCE(SUM(amount),0) FROM student_payments WHERE student_id = :s AND bill_id = :b";
            Query qp = em.createNativeQuery(sqlPaid);
            qp.setParameter("s", studentId);
            qp.setParameter("b", billId);
            Number totalPaidNum = (Number) qp.getSingleResult();
            Double totalPaid = totalPaidNum == null ? 0.0 : totalPaidNum.doubleValue();

            // outstanding and credit
            double outstanding = amount - totalPaid;
            double credit = outstanding < 0 ? -outstanding : 0.0;
            if (outstanding < 0) outstanding = 0.0;

            AssignedBillDTO dto = new AssignedBillDTO();
            dto.setAssignmentId(assignmentId);
            dto.setBillId(billId);
            dto.setAmount(amount);
            dto.setDescription(description);
            dto.setTotalPaid(totalPaid);
            dto.setOutstanding(outstanding);
            dto.setCredit(credit);

            result.add(dto);
        }

        return result;
    }

    /**
     * Insert a payment row into student_payments table (native insert).
     * We set server payment_date = now(); we insert only columns that exist in your DB:
     * (bill_id, description, amount, payment_date, student_id)
     *
     * Returns a PaymentDto with inserted info (id is not retrieved here because
     * retrieving generated id via native SQL differs by DB; we return the details)
     */
    @Transactional
    public PaymentDto makePayment(Long studentId, Long billId, PaymentDto request) {
        Objects.requireNonNull(studentId);
        Objects.requireNonNull(billId);
        Objects.requireNonNull(request);
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }

        // Optional: check that student exists
        String sqlCheckStudent = "SELECT COUNT(*) FROM students WHERE student_id = :s";
        Query qc = em.createNativeQuery(sqlCheckStudent);
        qc.setParameter("s", studentId);
        Number cnt = (Number) qc.getSingleResult();
        if (cnt == null || cnt.intValue() == 0) {
            throw new IllegalArgumentException("student not found: " + studentId);
        }

        // Optional: check that bill exists
        String sqlCheckBill = "SELECT COUNT(*) FROM bills WHERE id = :b";
        Query qcb = em.createNativeQuery(sqlCheckBill);
        qcb.setParameter("b", billId);
        Number cntB = (Number) qcb.getSingleResult();
        if (cntB == null || cntB.intValue() == 0) {
            throw new IllegalArgumentException("bill not found: " + billId);
        }

        // Insert into student_payments - use columns that exist in your DB snapshot
        String insertSql = "INSERT INTO student_payments (bill_id, description, amount, payment_date, student_id) " +
                "VALUES (:billId, :desc, :amount, :paymentDate, :studentId)";
        Query insertQ = em.createNativeQuery(insertSql);
        insertQ.setParameter("billId", billId);
        insertQ.setParameter("desc", request.getDescription() == null ? "" : request.getDescription());
        insertQ.setParameter("amount", request.getAmount());
        insertQ.setParameter("paymentDate", LocalDateTime.now());
        insertQ.setParameter("studentId", studentId);

        insertQ.executeUpdate(); // run insert

        // Build response DTO (we won't fetch generated id here; if you want it we can SELECT last insert id)
        PaymentDto resp = new PaymentDto();
        resp.setStudentId(studentId);
        resp.setBillId(billId);
        resp.setAmount(request.getAmount());
        resp.setDescription(request.getDescription());
        resp.setPaymentDate(LocalDateTime.now());

        return resp;
    }
}
