package com.felloh.sdk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PaymentOptionsTest {

    @Test
    public void defaultValues() {
        PaymentOptions options = new PaymentOptions();

        assertEquals(Environment.PRODUCTION, options.getEnvironment());
        assertFalse(options.isMoto());
        assertNotNull(options.getDesign());
        assertTrue(options.getDesign().isPayButton());
        assertTrue(options.getDesign().isStoreCard());
    }

    @Test
    public void setEnvironment() {
        PaymentOptions options = new PaymentOptions()
                .setEnvironment(Environment.SANDBOX);

        assertEquals(Environment.SANDBOX, options.getEnvironment());
    }

    @Test
    public void setMoto() {
        PaymentOptions options = new PaymentOptions()
                .setMoto(true);

        assertTrue(options.isMoto());
    }

    @Test
    public void setDesign() {
        PaymentDesign design = new PaymentDesign(false, false);
        PaymentOptions options = new PaymentOptions()
                .setDesign(design);

        assertFalse(options.getDesign().isPayButton());
        assertFalse(options.getDesign().isStoreCard());
    }

    @Test
    public void fluentChaining() {
        PaymentOptions options = new PaymentOptions()
                .setEnvironment(Environment.STAGING)
                .setMoto(true)
                .setDesign(new PaymentDesign(false, true));

        assertEquals(Environment.STAGING, options.getEnvironment());
        assertTrue(options.isMoto());
        assertFalse(options.getDesign().isPayButton());
        assertTrue(options.getDesign().isStoreCard());
    }
}
