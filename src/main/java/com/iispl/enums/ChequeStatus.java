package com.iispl.enums;

public enum ChequeStatus {

    PENDING,     // After entry (Page 1)

    VALIDATED,   // Passed validation (Page 2)

    FAILED,      // Failed at validation

    BATCHED,     // Added to batch

    SENT_TO_NPCI,

    CLEARED,

    REJECTED
}