package com.felloh.sdk;

import androidx.annotation.NonNull;

/**
 * Configuration options for the Felloh Payment SDK.
 */
public class PaymentOptions {
    private Environment environment = Environment.PRODUCTION;
    private boolean moto = false;
    private PaymentDesign design = new PaymentDesign();

    public PaymentOptions() {
    }

    @NonNull
    public Environment getEnvironment() {
        return environment;
    }

    public PaymentOptions setEnvironment(@NonNull Environment environment) {
        this.environment = environment;
        return this;
    }

    public boolean isMoto() {
        return moto;
    }

    public PaymentOptions setMoto(boolean moto) {
        this.moto = moto;
        return this;
    }

    @NonNull
    public PaymentDesign getDesign() {
        return design;
    }

    public PaymentOptions setDesign(@NonNull PaymentDesign design) {
        this.design = design;
        return this;
    }
}
