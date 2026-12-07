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


public class BalanceAdjustmentTest {

    static int passed = 0;
    static int failed = 0;

  
    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    // Compares two doubles with a small tolerance
    static boolean same(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    // Resets DataStore and creates customer 1 with the given balance
    static Customer freshCustomer(double balance) {
        DataStore.customers.clear();
        DataStore.subscriptions.clear();
        Customer c = new Customer(1, "Test", "0500000000", balance);
        DataStore.customers.add(c);
        return c;
    }

    // Adds a subscription for customer 1
    static Subscription addSubscription(double credit, LocalDate expiry) {
        Subscription s = new Subscription(1, 1, LocalDate.now(), credit, credit, expiry);
        DataStore.subscriptions.add(s);
        return s;
    }

    public static void main(String[] args) {
        BalanceAdjustment ba = new BalanceAdjustment();

        // Invalid input cases
        freshCustomer(0);
        check("Amount = 0 is rejected",
                !ba.adjustBalance(1, 0, PaymentMethod.DIRECT));
        check("Negative amount is rejected",
                !ba.adjustBalance(1, -5, PaymentMethod.DIRECT));
        check("Null payment method is rejected",
                !ba.adjustBalance(1, 50, null));
        check("Unknown customer is rejected",
                !ba.adjustBalance(99, 50, PaymentMethod.DIRECT));

        // Direct payment = balance must not change
        Customer c = freshCustomer(0);
        check("Direct returns true",
                ba.adjustBalance(1, 50, PaymentMethod.DIRECT));
        check("Direct does not change balance",
                same(c.getAccountBalance(), 0));

        // Debt payment= balance becomes negative
        c = freshCustomer(0);
        check("Debt returns true",
                ba.adjustBalance(1, 70, PaymentMethod.DEBT));
        check("Debt makes balance -70",
                same(c.getAccountBalance(), -70));

        // Blocked customer (negative balance)
        c = freshCustomer(-70);
        check("Negative balance blocks Direct",
                !ba.adjustBalance(1, 10, PaymentMethod.DIRECT));
        check("Negative balance blocks Debt",
                !ba.adjustBalance(1, 10, PaymentMethod.DEBT));
        check("Balance stays -70 after blocked orders",
                same(c.getAccountBalance(), -70));

        // Subscription = enough credit
        c = freshCustomer(0);
        Subscription s = addSubscription(100, LocalDate.now().plusMonths(3));
        check("Subscription with enough credit returns true",
                ba.adjustBalance(1, 40, PaymentMethod.SUBSCRIPTION));
        check("Subscription credit becomes 60",
                same(s.getCreditBalance(), 60));
        check("Subscription does not change account balance",
                same(c.getAccountBalance(), 0));

        // Subscription= insufficient credit
        check("Subscription with insufficient credit returns false",
                !ba.adjustBalance(1, 500, PaymentMethod.SUBSCRIPTION));
        check("Credit unchanged after rejection",
                same(s.getCreditBalance(), 60));

        // Subscription= expired
        c = freshCustomer(0);
        s = addSubscription(100, LocalDate.now().minusDays(1));
        check("Expired subscription is rejected",
                !ba.adjustBalance(1, 10, PaymentMethod.SUBSCRIPTION));
        check("Expired subscription credit unchanged",
                same(s.getCreditBalance(), 100));

        // Subscription= expires today ( it is still valid)
        c = freshCustomer(0);
        s = addSubscription(100, LocalDate.now());
        check("Subscription expiring today is still valid",
                ba.adjustBalance(1, 10, PaymentMethod.SUBSCRIPTION));

        // Subscription= customer has no subscription
        c = freshCustomer(0);
        check("Customer with no subscription is rejected",
                !ba.adjustBalance(1, 10, PaymentMethod.SUBSCRIPTION));

        // Result summary
        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
    }
}