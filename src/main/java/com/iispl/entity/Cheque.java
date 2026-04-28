package com.iispl.entity;

import java.util.Date;

import com.iispl.enums.ChequeStatus;
import com.iispl.enums.FailedAt;
import com.iispl.enums.ValidationStatus;

public class Cheque {

    private int id;

    private String accountNo;
    private String ifsc;
    private String chequeNo;
    private double amount;
    private Date chequeDate;
    private String payeeName;

    // ✅ Transaction lifecycle (CREATED → SENT → CLEARED)
    private ChequeStatus status;

    // ✅ Validation flow (PENDING / PASS / FAIL)
    private ValidationStatus validationStatus;

    // ✅ Where it failed (if FAIL)
    private FailedAt failedAt;

    private String remarks;

    // ✅ VERY IMPORTANT (Batch grouping)
    private String batchId;

    // ✅ UI selection (checkbox use)
    private boolean selected;

    // =========================
    // GETTERS & SETTERS
    // =========================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getIfsc() {
        return ifsc;
    }

    public void setIfsc(String ifsc) {
        this.ifsc = ifsc;
    }

    public String getChequeNo() {
        return chequeNo;
    }

    public void setChequeNo(String chequeNo) {
        this.chequeNo = chequeNo;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Date getChequeDate() {
        return chequeDate;
    }

    public void setChequeDate(Date chequeDate) {
        this.chequeDate = chequeDate;
    }

    public String getPayeeName() {
        return payeeName;
    }

    public void setPayeeName(String payeeName) {
        this.payeeName = payeeName;
    }

    public ChequeStatus getStatus() {
        return status;
    }

    public void setStatus(ChequeStatus status) {
        this.status = status;
    }

    public ValidationStatus getValidationStatus() {
        return validationStatus;
    }

    public void setValidationStatus(ValidationStatus validationStatus) {
        this.validationStatus = validationStatus;
    }

    public FailedAt getFailedAt() {
        return failedAt;
    }

    public void setFailedAt(FailedAt failedAt) {
        this.failedAt = failedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}