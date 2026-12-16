package com.hcl.realestate.core.model;

import com.hcl.realestate.core.util.Constants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a monthly rent due entry generated for an active Lease (FR7 & FR8).
 * Demonstrates:
 * - Inheritance (extends BaseEntity)
 * - Encapsulation with validation guards
 * - java.time.LocalDate and LocalDateTime for billing schedules
 */
public class RentDue extends BaseEntity {

    private Long leaseId;
    private Long tenantId;
    private Long propertyId;
    private int installmentNumber;
    private LocalDate dueDate;
    private double amountDue;
    private String status;
    private LocalDateTime paidAt;
    private String paymentReference;

    public RentDue() {
        super();
        this.status = Constants.RENT_PENDING;
    }

    public RentDue(Long id, Long leaseId, Long tenantId, Long propertyId,
                   int installmentNumber, LocalDate dueDate, double amountDue, String status) {
        super(id);
        this.leaseId = leaseId;
        this.tenantId = tenantId;
        this.propertyId = propertyId;
        this.installmentNumber = installmentNumber;
        this.dueDate = dueDate;
        this.amountDue = amountDue;
        this.status = (status != null) ? status : Constants.RENT_PENDING;
    }

    public Long getLeaseId() {
        return leaseId;
    }

    public void setLeaseId(Long leaseId) {
        this.leaseId = leaseId;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public int getInstallmentNumber() {
        return installmentNumber;
    }

    public void setInstallmentNumber(int installmentNumber) {
        this.installmentNumber = installmentNumber;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public void setAmountDue(double amountDue) {
        if (amountDue < 0) {
            throw new IllegalArgumentException("Amount due cannot be negative.");
        }
        this.amountDue = amountDue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public boolean isPaid() {
        return Constants.RENT_PAID.equalsIgnoreCase(this.status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RentDue that)) return false;
        if (getId() != null && that.getId() != null) {
            return Objects.equals(getId(), that.getId());
        }
        return Objects.equals(leaseId, that.leaseId) && installmentNumber == that.installmentNumber;
    }

    @Override
    public int hashCode() {
        return getId() != null ? Objects.hash(getId()) : Objects.hash(leaseId, installmentNumber);
    }

    @Override
    public String toString() {
        return "RentDue{" +
                "id=" + getId() +
                ", leaseId=" + leaseId +
                ", installment=" + installmentNumber +
                ", dueDate=" + dueDate +
                ", amount=INR " + String.format("%,.2f", amountDue) +
                ", status='" + status + '\'' +
                '}';
    }
}
