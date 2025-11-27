package com.student.backend.controller;

import com.student.backend.dto.AssignedBillDTO;
import com.student.backend.dto.PaymentDto;
import com.student.backend.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * GET /api/students/{studentId}/bills
     */
    @GetMapping("/students/{studentId}/bills")
    public ResponseEntity<List<AssignedBillDTO>> getAssignedBills(@PathVariable Long studentId) {
        List<AssignedBillDTO> list = paymentService.getAssignedBills(studentId);
        return ResponseEntity.ok(list);
    }

    /**
     * POST /api/students/{studentId}/bills/{billId}/payments
     * Body: PaymentDto (amount, description optional). paymentDate from server.
     */
    @PostMapping("/students/{studentId}/bills/{billId}/payments")
    public ResponseEntity<?> makePayment(
            @PathVariable Long studentId,
            @PathVariable Long billId,
            @RequestBody PaymentDto paymentDto
    ) {
        // basic validation
        if (paymentDto == null || paymentDto.getAmount() == null) {
            return ResponseEntity.badRequest().body("amount is required");
        }
        if (paymentDto.getAmount() <= 0) {
            return ResponseEntity.badRequest().body("amount must be > 0");
        }

        PaymentDto created = paymentService.makePayment(studentId, billId, paymentDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
