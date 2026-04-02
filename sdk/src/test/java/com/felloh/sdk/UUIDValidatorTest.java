package com.felloh.sdk;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UUIDValidatorTest {

    @Test
    public void validUUID() {
        assertTrue(UUIDValidator.isValid("550e8400-e29b-41d4-a716-446655440000"));
    }

    @Test
    public void validUUIDUppercase() {
        assertTrue(UUIDValidator.isValid("550E8400-E29B-41D4-A716-446655440000"));
    }

    @Test
    public void validUUIDMixedCase() {
        assertTrue(UUIDValidator.isValid("550e8400-E29B-41d4-A716-446655440000"));
    }

    @Test
    public void invalidNull() {
        assertFalse(UUIDValidator.isValid(null));
    }

    @Test
    public void invalidEmpty() {
        assertFalse(UUIDValidator.isValid(""));
    }

    @Test
    public void invalidShort() {
        assertFalse(UUIDValidator.isValid("550e8400-e29b-41d4-a716"));
    }

    @Test
    public void invalidNoDashes() {
        assertFalse(UUIDValidator.isValid("550e8400e29b41d4a716446655440000"));
    }

    @Test
    public void invalidNonHex() {
        assertFalse(UUIDValidator.isValid("550e8400-e29b-41d4-a716-44665544000g"));
    }

    @Test
    public void invalidRandomString() {
        assertFalse(UUIDValidator.isValid("not-a-uuid"));
    }

    @Test
    public void invalidExtraCharacters() {
        assertFalse(UUIDValidator.isValid("550e8400-e29b-41d4-a716-446655440000-extra"));
    }
}
