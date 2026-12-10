/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class OrderProcessingTest {

    private OrderProcessing orderProcessing;

    @Before
    public void setUp() {
        // Clear previous test data
        DataStore.customers.clear();
        DataStore.services.clear();
        DataStore.orders.clear();
        DataStore.orderDetails.clear();
        DataStore.subscriptions.clear();

        DataStore.nextOrderId = 1;

        // Create test customer
        Customer customer = new Customer(
                1, "Sara", "0501234567", 0
        );
        DataStore.customers.add(customer);

        // Create test services
        DataStore.services.add(
                new Service(101, "Dress", "Women", "Wash & Iron", 20)
        );

        DataStore.services.add(
                new Service(102, "Abaya", "Women", "Iron Only", 10)
        );

        orderProcessing = new OrderProcessing();
    }

// Test 1: Successful Direct Payment
    @Test
    public void testDirectPayment() {
        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(101, 2, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNotNull(order);
        assertEquals(40.0, order.getTotalAmount(), 0.01);
    }

// Test 2: Successful Subscription Payment
    @Test
    public void testSubscriptionPayment() {
        DataStore.subscriptions.add(new Subscription(
                1, 1, LocalDate.now(), 100, 100,
                LocalDate.now().plusMonths(3)
        ));

        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(101, 2, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.SUBSCRIPTION,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNotNull(order);
        assertEquals(60.0,
                DataStore.subscriptions.get(0).getCreditBalance(), 0.01);
    }

// Test 3: Successful Debt Payment
    @Test
    public void testDebtPayment() {
        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(102, 2, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DEBT,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNotNull(order);
        assertEquals(-20.0,
                DataStore.customers.get(0).getAccountBalance(), 0.01);
    }

// Test 4: Insufficient Subscription Credit
    @Test
    public void testInsufficientSubscriptionCredit() {
        DataStore.subscriptions.add(new Subscription(
                1, 1, LocalDate.now(), 10, 10,
                LocalDate.now().plusMonths(3)
        ));

        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(101, 2, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.SUBSCRIPTION,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNull(order);
    }

    // Test 5: Customer with Overdue Debt
    @Test
    public void testCustomerWithOverdueDebt() {
        LocalDate debtDate = LocalDate.of(2026, 12, 10);
        DataStore.customers.get(0).setAccountBalance(-20, debtDate);

        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(102, 1, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL,
                LocalDate.of(2027, 1, 3),
                LocalDate.of(2027, 1, 1)
        );

        assertNull(order);
    }
    
    // Test 6: Customer Can Order During the Same Debt Month
    @Test
    public void testCustomerCanOrderDuringDebtMonth() {
        LocalDate debtDate = LocalDate.of(2026, 12, 10);
        DataStore.customers.get(0).setAccountBalance(-20, debtDate);

        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(102, 1, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL,
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 12)
        );

        assertNotNull(order);
    }
    // Test 7: Non-existing Customer
    @Test
    public void testNonExistingCustomer() {
        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(101, 1, 0));

        Order order = orderProcessing.createOrder(
                999, details, PaymentMethod.DIRECT,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNull(order);
    }

    // Test 8: Non-existing Service
    @Test
    public void testNonExistingService() {
        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(999, 1, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNull(order);
    }

    // Test 9: Zero Quantity
    @Test
    public void testZeroQuantity() {
        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(101, 0, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNull(order);
    }

    // Test 10: Empty Order Details
    @Test
    public void testEmptyOrderDetails() {
        List<OrderDetail> details = new ArrayList<>();

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL, LocalDate.now().plusDays(2)
        );

        assertNull(order);
    }

    // Test 11: Past Pickup Date
    @Test
    public void testPastPickupDate() {
        List<OrderDetail> details = new ArrayList<>();
        details.add(new OrderDetail(101, 1, 0));

        Order order = orderProcessing.createOrder(
                1, details, PaymentMethod.DIRECT,
                OrderType.NORMAL, LocalDate.now().minusDays(1)
        );

        assertNull(order);

    }
    
}
