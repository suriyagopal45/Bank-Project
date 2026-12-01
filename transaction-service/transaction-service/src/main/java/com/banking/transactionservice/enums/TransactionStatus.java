package com.banking.transactionservice.enums;

/**
 * Transaction Flow
 * PENDING--> PROCESSING--> COMPLETED IF ITS (CLEAN TRANSACTION)
 *
 *                      --> PENDING_VERIFICATION (SUSPICIOUS DETECTED)
 *                         if success COMPLETED
 *                         else failed the verification
 *                         FLAGGED (SAGA REFUND )
 * ELSE
 * PENDING--> PROCESSING --> FAILED
 *
 */
public enum TransactionStatus {
    PENDING,
    PROCESSING,
    PENDING_VERIFY,
    COMPLETED,
    FAILED,
    FLAGGED


}
