package com.felloh.sdk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class PaymentStatusTest {

    @Test
    public void statusValues() {
        assertEquals("preload", PaymentStatus.PRELOAD.getValue());
        assertEquals("rendered", PaymentStatus.RENDERED.getValue());
        assertEquals("processing", PaymentStatus.PROCESSING.getValue());
        assertEquals("success", PaymentStatus.SUCCESS.getValue());
        assertEquals("declined", PaymentStatus.DECLINED.getValue());
    }

    @Test
    public void fromValidValue() {
        assertEquals(PaymentStatus.PRELOAD, PaymentStatus.fromValue("preload"));
        assertEquals(PaymentStatus.SUCCESS, PaymentStatus.fromValue("success"));
        assertEquals(PaymentStatus.DECLINED, PaymentStatus.fromValue("declined"));
        assertEquals(PaymentStatus.PROCESSING, PaymentStatus.fromValue("processing"));
        assertEquals(PaymentStatus.RENDERED, PaymentStatus.fromValue("rendered"));
    }

    @Test
    public void fromInvalidValue() {
        assertNull(PaymentStatus.fromValue("unknown"));
        assertNull(PaymentStatus.fromValue(""));
        assertNull(PaymentStatus.fromValue(null));
    }
}
