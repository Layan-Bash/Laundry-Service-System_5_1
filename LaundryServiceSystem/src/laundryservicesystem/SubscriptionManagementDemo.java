/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

import java.time.LocalDate;

/**
 * Runs the Subscription Management function with sample data.
 * Used for the "application is running" screenshot and the output file.
 *
 * @author Layan
 */
public class SubscriptionManagementDemo {

    public static void main(String[] args) {

        // Sample customers
        DataStore.customers.add(new Customer(1, "Sara", "0501111111", 0));
        DataStore.customers.add(new Customer(2, "Noura", "0502222222", 0));
        DataStore.customers.add(new Customer(3, "Reem", "0503333333", 0));

        SubscriptionManagement sm = new SubscriptionManagement();
        LocalDate today = LocalDate.now();

        System.out.println("===== Subscription Management =====");

        // 1. Customers buy prepaid subscriptions
        Subscription s1 = sm.purchaseSubscription(1, 200);
        System.out.println("Sara bought a subscription: 200.0 SAR, expires on " + s1.getExpiryDate());

        Subscription s2 = sm.purchaseSubscription(2, 100);
        System.out.println("Noura bought a subscription: 100.0 SAR, expires on " + s2.getExpiryDate());

        // 2. Invalid purchases are rejected
        if (sm.purchaseSubscription(3, 0) == null) {
            System.out.println("Reem: subscription rejected (amount must be more than 0)");
        }
        if (sm.purchaseSubscription(99, 150) == null) {
            System.out.println("Customer 99: subscription rejected (customer not found)");
        }

        // 3. Sara pays an order with her subscription (Balance Adjustment)
        BalanceAdjustment ba = new BalanceAdjustment();
        if (ba.adjustBalance(1, 50, PaymentMethod.SUBSCRIPTION)) {
            System.out.println("Sara paid a 50.0 SAR order with her subscription. Credit left: "
                    + s1.getCreditBalance());
        }

        // 4. Check expiry
        System.out.println("Is Sara's subscription expired today? " + sm.isExpired(s1, today));
        System.out.println("Is it expired the day after " + s1.getExpiryDate() + "? "
                + sm.isExpired(s1, s1.getExpiryDate().plusDays(1)));

        // 5. Save the output file
        sm.saveToFile(SubscriptionManagement.OUTPUT_FILE);
        System.out.println("Subscriptions saved to: " + SubscriptionManagement.OUTPUT_FILE);
    }

}
