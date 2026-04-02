package com.felloh.sdk;

/**
 * Payment lifecycle status.
 */
public enum PaymentStatus {
    PRELOAD("preload"),
    RENDERED("rendered"),
    PROCESSING("processing"),
    SUCCESS("success"),
    DECLINED("declined");

    private final String value;

    PaymentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static PaymentStatus fromValue(String value) {
        for (PaymentStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        return null;
    }
}
