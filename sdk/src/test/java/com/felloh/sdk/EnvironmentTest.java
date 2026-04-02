package com.felloh.sdk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EnvironmentTest {

    @Test
    public void productionUrl() {
        assertEquals("https://pay.felloh.com/embed/", Environment.PRODUCTION.getBaseUrl());
    }

    @Test
    public void stagingUrl() {
        assertEquals("https://pay.staging.felloh.com/embed/", Environment.STAGING.getBaseUrl());
    }

    @Test
    public void sandboxUrl() {
        assertEquals("https://pay.sandbox.felloh.com/embed/", Environment.SANDBOX.getBaseUrl());
    }

    @Test
    public void allEnvironmentsEndWithSlash() {
        for (Environment env : Environment.values()) {
            assertTrue(env.getBaseUrl().endsWith("/"));
        }
    }

    @Test
    public void allEnvironmentsUseHttps() {
        for (Environment env : Environment.values()) {
            assertTrue(env.getBaseUrl().startsWith("https://"));
        }
    }
}
