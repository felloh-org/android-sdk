package com.felloh.sdk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class TransactionDataTest {

    @Test
    public void withTransactionId() {
        TransactionData data = new TransactionData("550e8400-e29b-41d4-a716-446655440000");
        assertEquals("550e8400-e29b-41d4-a716-446655440000", data.getTransactionId());
    }

    @Test
    public void withNullTransactionId() {
        TransactionData data = new TransactionData(null);
        assertNull(data.getTransactionId());
    }
}
