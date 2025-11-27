package com.student.backend.mapper;

import com.student.backend.dto.AssignedBillDTO;
import com.student.backend.entity.Bill;
import com.student.backend.entity.StudentBill;

public class EntityMapper {

    public static AssignedBillDTO toAssignedDto(StudentBill sb, Double totalPaid) {
        Bill bill = sb.getBill();
        AssignedBillDTO dto = new AssignedBillDTO();
        dto.setAssignmentId(sb.getId());
        dto.setBillId(bill.getId());
        dto.setDescription(bill.getDescription());
        dto.setAmount(bill.getAmount());
        dto.setTotalPaid(totalPaid == null ? 0.0 : totalPaid);
        dto.setOutstanding((bill.getAmount() - dto.getTotalPaid()));
        return dto;
    }
}
