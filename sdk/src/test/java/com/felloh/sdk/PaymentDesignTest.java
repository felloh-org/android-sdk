package com.felloh.sdk;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PaymentDesignTest {

    @Test
    public void defaultValues() {
        PaymentDesign design = new PaymentDesign();

        assertTrue(design.isPayButton());
        assertTrue(design.isStoreCard());
    }

    @Test
    public void constructorWithValues() {
        PaymentDesign design = new PaymentDesign(false, false);

        assertFalse(design.isPayButton());
        assertFalse(design.isStoreCard());
    }

    @Test
    public void setters() {
        PaymentDesign design = new PaymentDesign();
        design.setPayButton(false);
        design.setStoreCard(false);

        assertFalse(design.isPayButton());
        assertFalse(design.isStoreCard());
    }
}
