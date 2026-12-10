/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

/**
 *
 * @author Layan
 */
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;

public class SubscriptionManagement {

    public static final String OUTPUT_FILE = "subscriptions.txt";

    // customer buys a subscription today
    public Subscription purchaseSubscription(
            int customerId,
            double amountPaid) {

        return purchaseSubscription(customerId, amountPaid, LocalDate.now());
    }

    // customer buys a subscription on a given date
    public Subscription purchaseSubscription(
            int customerId,
            double amountPaid,
            LocalDate purchaseDate) {

        if (amountPaid <= 0 || purchaseDate == null) {
            return null;
        }

        // Find the customer
        Customer customer = null;

        for (Customer c : DataStore.customers) {
            if (c.getCustomerId() == customerId) {
                customer = c;
                break;
            }
        }

        if (customer == null) {
            return null;
        }
        
        // Do not allow customers with overdue debt to purchase a new subscription
        if (customer.hasOverdueDebt(purchaseDate)) {
            return null;
        }
        
        // Subscription ends exactly 3 months after the purchase date
        LocalDate expiryDate = purchaseDate.plusMonths(3);

        int subscriptionId = DataStore.subscriptions.size() + 1;

        // At the start the credit balance = the amount paid
        Subscription subscription = new Subscription(
                subscriptionId,
                customerId,
                purchaseDate,
                amountPaid,
                amountPaid,
                expiryDate
        );

        DataStore.subscriptions.add(subscription);
        saveToFile(OUTPUT_FILE);

        return subscription;
    }

    // returns the customer's subscription that is still valid on this date
    public Subscription getActiveSubscription(int customerId, LocalDate today) {
        for (Subscription s : DataStore.subscriptions) {
            if (s.getCustomerId() == customerId && !isExpired(s, today)) {
                return s;
            }
        }
        return null;
    }

    // still valid on the expiry day, expired the day after
    public boolean isExpired(Subscription subscription, LocalDate today) {
        return today.isAfter(subscription.getExpiryDate());
    }

    // write all subscriptions to the output file
    public void saveToFile(String fileName) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(fileName));
            writer.println("SubscriptionID,CustomerID,PurchaseDate,AmountPaid,CreditBalance,ExpiryDate");

            for (Subscription s : DataStore.subscriptions) {
                writer.println(s.getSubscriptionId() + ","
                        + s.getCustomerId() + ","
                        + s.getPurchaseDate() + ","
                        + s.getAmountPaid() + ","
                        + s.getCreditBalance() + ","
                        + s.getExpiryDate());
            }

            writer.close();
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }

}
