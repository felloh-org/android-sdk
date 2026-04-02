package com.felloh.sdk;

import androidx.annotation.Nullable;

/**
 * Data returned with payment events containing the transaction ID.
 */
public class TransactionData {
    private final String transactionId;

    public TransactionData(@Nullable String transactionId) {
        this.transactionId = transactionId;
    }

    @Nullable
    public String getTransactionId() {
        return transactionId;
    }
}
