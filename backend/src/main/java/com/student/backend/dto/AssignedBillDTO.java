package com.student.backend.dto;

public class AssignedBillDTO {
    private Long assignmentId; // student_bills.id
    private Long billId;
    private String description;
    private Double amount;
    private Double totalPaid;
    private Double outstanding;
    private Double credit;

    public AssignedBillDTO() {}

    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
    public Long getBillId() { return billId; }
    public void setBillId(Long billId) { this.billId = billId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public Double getTotalPaid() { return totalPaid; }
    public void setTotalPaid(Double totalPaid) { this.totalPaid = totalPaid; }
    public Double getOutstanding() { return outstanding; }
    public void setOutstanding(Double outstanding) { this.outstanding = outstanding; }
    public Double getCredit() { return credit; }
    public void setCredit(Double credit) { this.credit = credit; }
}
