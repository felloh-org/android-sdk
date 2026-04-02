package com.felloh.sdk;

import androidx.annotation.NonNull;

/**
 * Listener for payment lifecycle events.
 */
public interface PaymentEventListener {
    /**
     * Called when the payment form has been rendered and is ready for interaction.
     */
    default void onRender() {}

    /**
     * Called when the payment has been successfully processed.
     *
     * @param data transaction data containing the transaction ID
     */
    default void onSuccess(@NonNull TransactionData data) {}

    /**
     * Called when the payment has been declined.
     *
     * @param data transaction data containing the transaction ID
     */
    default void onDecline(@NonNull TransactionData data) {}

    /**
     * Called when the payment has been submitted and is being processed.
     *
     * @param data transaction data containing the transaction ID
     */
    default void onProcessing(@NonNull TransactionData data) {}
}
