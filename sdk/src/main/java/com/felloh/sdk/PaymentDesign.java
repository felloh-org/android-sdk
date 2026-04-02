package com.felloh.sdk;

/**
 * Configuration for the payment form appearance.
 */
public class PaymentDesign {
    private boolean payButton = true;
    private boolean storeCard = true;

    public PaymentDesign() {
    }

    public PaymentDesign(boolean payButton, boolean storeCard) {
        this.payButton = payButton;
        this.storeCard = storeCard;
    }

    public boolean isPayButton() {
        return payButton;
    }

    public void setPayButton(boolean payButton) {
        this.payButton = payButton;
    }

    public boolean isStoreCard() {
        return storeCard;
    }

    public void setStoreCard(boolean storeCard) {
        this.storeCard = storeCard;
    }
}
