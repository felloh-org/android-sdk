package com.felloh.sdk;

import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class FellohPaymentsTest {

    private static final String TEST_PUBLIC_KEY = "pk_test_abc123";
    private static final String TEST_ECOMMERCE_ID = "550e8400-e29b-41d4-a716-446655440000";

    private ViewGroup container;

    @Before
    public void setUp() {
        container = new FrameLayout(RuntimeEnvironment.getApplication());
    }

    @Test
    public void constructorWithDefaults() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);

        assertNotNull(payments);
        assertEquals(PaymentStatus.PRELOAD, payments.getStatus());
    }

    @Test
    public void constructorWithOptions() {
        PaymentOptions options = new PaymentOptions()
                .setEnvironment(Environment.SANDBOX)
                .setMoto(true);

        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY, options);

        assertNotNull(payments);
        assertEquals(PaymentStatus.PRELOAD, payments.getStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorNullContainer() {
        new FellohPayments(null, TEST_PUBLIC_KEY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorNullPublicKey() {
        new FellohPayments(container, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorEmptyPublicKey() {
        new FellohPayments(container, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorBlankPublicKey() {
        new FellohPayments(container, "   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void renderInvalidUUID() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        payments.render("not-a-uuid");
    }

    @Test
    public void renderValidUUID() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        FellohPayments result = payments.render(TEST_ECOMMERCE_ID);

        assertEquals(payments, result);
    }

    @Test
    public void renderAddsWebViewToContainer() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        payments.render(TEST_ECOMMERCE_ID);

        assertEquals(1, container.getChildCount());
    }

    @Test
    public void destroyRemovesWebView() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        payments.render(TEST_ECOMMERCE_ID);
        payments.destroy();

        assertEquals(0, container.getChildCount());
    }

    @Test
    public void destroyBeforeRenderDoesNotCrash() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        payments.destroy();
    }

    @Test
    public void payBeforeRenderDoesNotCrash() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        payments.pay();
    }

    @Test
    public void initialTransactionDataIsNull() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        assertNotNull(payments.getTransactionData());
        assertEquals(null, payments.getTransactionData().getTransactionId());
    }

    @Test
    public void setEventListenerDoesNotCrash() {
        FellohPayments payments = new FellohPayments(container, TEST_PUBLIC_KEY);
        payments.setEventListener(new PaymentEventListener() {});
        payments.setEventListener(null);
    }
}
