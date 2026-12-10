/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class SubscriptionManagementTest {

    private SubscriptionManagement instance;

    @Before
    public void setUp() {
        // Clear previous test data
        DataStore.customers.clear();
        DataStore.subscriptions.clear();

        // Create test customer
        DataStore.customers.add(new Customer(1, "Sara", "0501234567", 0));

        instance = new SubscriptionManagement();
    }

    @After
    public void tearDown() {
        new File("test_subscriptions.txt").delete();
    }

// Test 1: Expiry date is exactly 3 months after purchase
    @Test
    public void testExpiryDate() {
        System.out.println("purchaseSubscription: expiry date");
        //Testing Data
        int customerId = 1;
        double amountPaid = 300;
        LocalDate purchaseDate = LocalDate.of(2027, 1, 15);
        //Expected result based on the given testing data
        LocalDate expResult = LocalDate.of(2027, 4, 15);
        //Calling the method
        Subscription result = instance.purchaseSubscription(customerId, amountPaid, purchaseDate);
        //Comparing the expected value with the actual result
        assertEquals(expResult, result.getExpiryDate());
    }

// Test 2: Purchase at end of month (31 Jan -> 30 Apr)
    @Test
    public void testExpiryDate_endOfMonth() {
        System.out.println("purchaseSubscription: end of month");
        Subscription result = instance.purchaseSubscription(1, 300, LocalDate.of(2027, 1, 31));

        assertEquals(LocalDate.of(2027, 4, 30), result.getExpiryDate());
    }

// Test 3: Valid purchase is saved in DataStore
    @Test
    public void testPurchaseSubscription_valid() {
        System.out.println("purchaseSubscription: valid");
        Subscription result = instance.purchaseSubscription(1, 300, LocalDate.of(2027, 1, 15));

        assertNotNull(result);
        assertEquals(1, DataStore.subscriptions.size());
        assertEquals(300.0, result.getCreditBalance(), 0.01);
    }

// Test 4: Zero amount
    @Test
    public void testPurchaseSubscription_zeroAmount() {
        System.out.println("purchaseSubscription: zero amount");
        Subscription result = instance.purchaseSubscription(1, 0, LocalDate.of(2027, 1, 15));

        assertNull(result);
        assertEquals(0, DataStore.subscriptions.size());
    }

// Test 5: Negative amount
    @Test
    public void testPurchaseSubscription_negativeAmount() {
        System.out.println("purchaseSubscription: negative amount");
        Subscription result = instance.purchaseSubscription(1, -50, LocalDate.of(2027, 1, 15));

        assertNull(result);
    }

// Test 6: Non-existing customer
    @Test
    public void testPurchaseSubscription_nonExistingCustomer() {
        System.out.println("purchaseSubscription: non-existing customer");
        Subscription result = instance.purchaseSubscription(999, 300, LocalDate.of(2027, 1, 15));

        assertNull(result);
    }

// Test 7: Subscription is still valid on the expiry day
    @Test
    public void testIsExpired_False() {
        System.out.println("isExpired: False");
        Subscription s = instance.purchaseSubscription(1, 300, LocalDate.of(2027, 1, 15));

        boolean result = instance.isExpired(s, LocalDate.of(2027, 4, 15));

        assertFalse(result);
    }

// Test 8: Subscription is expired the day after
    @Test
    public void testIsExpired_True() {
        System.out.println("isExpired: True");
        Subscription s = instance.purchaseSubscription(1, 300, LocalDate.of(2027, 1, 15));

        boolean result = instance.isExpired(s, LocalDate.of(2027, 4, 16));

        assertTrue(result);
    }

// Test 9: No active subscription after expiry
    @Test
    public void testGetActiveSubscription_expired() {
        System.out.println("getActiveSubscription: expired");
        instance.purchaseSubscription(1, 300, LocalDate.of(2027, 1, 15));

        Subscription result = instance.getActiveSubscription(1, LocalDate.of(2027, 5, 1));

        assertNull(result);
    }

// Test 10: Subscription can pay an order (with Balance Adjustment)
    @Test
    public void testSubscriptionUsedForPayment() {
        System.out.println("subscription used for payment");
        Subscription s = instance.purchaseSubscription(1, 100);

        BalanceAdjustment balanceAdjustment = new BalanceAdjustment();
        boolean paid = balanceAdjustment.adjustBalance(1, 40, PaymentMethod.SUBSCRIPTION);

        assertTrue(paid);
        assertEquals(60.0, s.getCreditBalance(), 0.01);
    }

// Test 11: Subscriptions are written to the output file
    @Test
    public void testSaveToFile() throws IOException {
        System.out.println("saveToFile");
        instance.purchaseSubscription(1, 300, LocalDate.of(2027, 1, 15));

        instance.saveToFile("test_subscriptions.txt");
        List<String> lines = Files.readAllLines(new File("test_subscriptions.txt").toPath());

        assertEquals(2, lines.size()); // header + 1 subscription
        assertEquals("1,1,2027-01-15,300.0,300.0,2027-04-15", lines.get(1));
    }
    
    // Test 12: Customer with overdue debt cannot purchase a subscription
    @Test
    public void testPurchaseSubscription_withOverdueDebt() {
        LocalDate debtDate = LocalDate.of(2026, 12, 10);

        DataStore.customers.get(0).setAccountBalance(-20, debtDate);

        Subscription result = instance.purchaseSubscription(
                1, 300, LocalDate.of(2027, 1, 1)
        );

        assertNull(result);
        assertEquals(0, DataStore.subscriptions.size());
    }

}
