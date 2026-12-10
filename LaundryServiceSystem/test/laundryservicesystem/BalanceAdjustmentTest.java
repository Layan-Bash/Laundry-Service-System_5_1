/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

/**
 *
 * @author alhar
 */


import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class BalanceAdjustmentTest {

    private BalanceAdjustment ba;
    private Customer customer;

    @Before
    public void setUp() {
        DataStore.customers.clear();
        DataStore.subscriptions.clear();
        ba = new BalanceAdjustment();
        customer = new Customer(1, "Test", "0500000000", 0);
        DataStore.customers.add(customer);
    }

    private Subscription addSubscription(double credit, LocalDate expiry) {
        Subscription s = new Subscription(1, 1, LocalDate.now(), credit, credit, expiry);
        DataStore.subscriptions.add(s);
        return s;
    }

    @Test
    public void testZeroAmountRejected() {
        assertFalse(ba.adjustBalance(1, 0, PaymentMethod.DIRECT));
    }

    @Test
    public void testNegativeAmountRejected() {
        assertFalse(ba.adjustBalance(1, -5, PaymentMethod.DIRECT));
    }

    @Test
    public void testNullPaymentMethodRejected() {
        assertFalse(ba.adjustBalance(1, 50, null));
    }

    @Test
    public void testUnknownCustomerRejected() {
        assertFalse(ba.adjustBalance(99, 50, PaymentMethod.DIRECT));
    }

    @Test
    public void testDirectDoesNotChangeBalance() {
        assertTrue(ba.adjustBalance(1, 50, PaymentMethod.DIRECT));
        assertEquals(0, customer.getAccountBalance(), 0.001);
    }

    @Test
    public void testDebtMakesBalanceNegative() {
        assertTrue(ba.adjustBalance(1, 70, PaymentMethod.DEBT));
        assertEquals(-70, customer.getAccountBalance(), 0.001);
    }

    @Test
    public void testOverdueDebtBlocksAllPaymentMethods() {
        LocalDate debtDate = LocalDate.of(2026, 12, 10);
        LocalDate today = LocalDate.of(2027, 1, 1);

        customer.setAccountBalance(-70, debtDate);

        Subscription s = addSubscription(
                100, LocalDate.of(2027, 4, 1)
        );

        assertFalse(ba.adjustBalance(
                1, 10, PaymentMethod.DIRECT, today
        ));

        assertFalse(ba.adjustBalance(
                1, 10, PaymentMethod.DEBT, today
        ));

        assertFalse(ba.adjustBalance(
                1, 10, PaymentMethod.SUBSCRIPTION, today
        ));

        assertEquals(-70, customer.getAccountBalance(), 0.001);
        assertEquals(100, s.getCreditBalance(), 0.001);
    }
    
    @Test
    public void testSubscriptionDeductsCredit() {
        Subscription s = addSubscription(100, LocalDate.now().plusMonths(3));
        assertTrue(ba.adjustBalance(1, 40, PaymentMethod.SUBSCRIPTION));
        assertEquals(60, s.getCreditBalance(), 0.001);
        assertEquals(0, customer.getAccountBalance(), 0.001);
    }

    @Test
    public void testSubscriptionInsufficientCredit() {
        Subscription s = addSubscription(100, LocalDate.now().plusMonths(3));
        assertFalse(ba.adjustBalance(1, 500, PaymentMethod.SUBSCRIPTION));
        assertEquals(100, s.getCreditBalance(), 0.001);
    }

    @Test
    public void testExpiredSubscriptionRejected() {
        Subscription s = addSubscription(100, LocalDate.now().minusDays(1));
        assertFalse(ba.adjustBalance(1, 10, PaymentMethod.SUBSCRIPTION));
        assertEquals(100, s.getCreditBalance(), 0.001);
    }

    @Test
    public void testSubscriptionExpiringTodayIsValid() {
        addSubscription(100, LocalDate.now());
        assertTrue(ba.adjustBalance(1, 10, PaymentMethod.SUBSCRIPTION));
    }

    @Test
    public void testNoSubscriptionRejected() {
        assertFalse(ba.adjustBalance(1, 10, PaymentMethod.SUBSCRIPTION));
    }
}