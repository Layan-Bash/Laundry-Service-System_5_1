/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;


import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class LaundryServiceSystem {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println(" Welcome to White Phil Laundry System");
        System.out.println("========================================");

        // 1. Initialize system data
        DataStore.customers.clear();
        DataStore.services.clear();
        DataStore.orders.clear();
        DataStore.orderDetails.clear();
        DataStore.subscriptions.clear();
        DataStore.nextOrderId = 1;

        LocalDate today = LocalDate.now();
        LocalDate pickupDate = today.plusDays(2);

        // 2. Add sample customers
        Customer sara = new Customer(1, "Sara", "0501111111", 0);
        Customer noura = new Customer(2, "Noura", "0502222222", 0);
        Customer reem = new Customer(3, "Reem", "0503333333", 0);

        DataStore.customers.add(sara);
        DataStore.customers.add(noura);
        DataStore.customers.add(reem);

        // 3. Add laundry services
        DataStore.services.add(
                new Service(101, "Thobe", "Men", "Wash & Iron", 4));

        DataStore.services.add(
                new Service(102, "Abaya", "Women", "Wash & Iron", 10));

        DataStore.services.add(
                new Service(103, "Double Blanket", "Home", "Wash Only", 20));

        System.out.println("\nSample customers and services added.");

        // 4. Subscription Management
        System.out.println("\n===== SUBSCRIPTION MANAGEMENT =====");

        SubscriptionManagement sm = new SubscriptionManagement();

        Subscription saraSubscription
                = sm.purchaseSubscription(1, 100);

        if (saraSubscription != null) {
            System.out.println("Sara purchased a subscription.");
            System.out.println("Amount paid: 100 SAR");
            System.out.println("Credit balance: "
                    + saraSubscription.getCreditBalance());
            System.out.println("Expiry date: "
                    + saraSubscription.getExpiryDate());
        }

        // 5. Order Processing and Balance Adjustment
        System.out.println("\n===== ORDER PROCESSING =====");

        OrderProcessing op = new OrderProcessing();

        // Sara: Direct payment
        List<OrderDetail> saraDetails = new ArrayList<>();
        saraDetails.add(new OrderDetail(101, 5, 0));

        Order saraOrder = op.createOrder(
                1, saraDetails,
                PaymentMethod.DIRECT,
                OrderType.NORMAL,
                pickupDate
        );

        System.out.println("Sara direct order created: "
                + (saraOrder != null));

        // Sara: Subscription payment
        List<OrderDetail> saraSubscriptionDetails = new ArrayList<>();
        saraSubscriptionDetails.add(new OrderDetail(102, 3, 0));

        Order subscriptionOrder = op.createOrder(
                1, saraSubscriptionDetails,
                PaymentMethod.SUBSCRIPTION,
                OrderType.NORMAL,
                pickupDate
        );

        System.out.println("Sara subscription order created: "
                + (subscriptionOrder != null));

        System.out.println("Remaining subscription credit: "
                + saraSubscription.getCreditBalance());

        // Noura: Debt payment
        List<OrderDetail> nouraDetails = new ArrayList<>();
        nouraDetails.add(new OrderDetail(103, 2, 0));

        Order debtOrder = op.createOrder(
                2, nouraDetails,
                PaymentMethod.DEBT,
                OrderType.URGENT,
                pickupDate
        );

        System.out.println("Noura debt order created: "
                + (debtOrder != null));

        System.out.println("Noura account balance: "
                + noura.getAccountBalance());

        // 6. Test insufficient subscription credit
        System.out.println("\n===== BALANCE ADJUSTMENT =====");

        BalanceAdjustment ba = new BalanceAdjustment();

        boolean insufficientCredit = ba.adjustBalance(
                1, 500, PaymentMethod.SUBSCRIPTION);

        System.out.println("Subscription payment with insufficient credit: "
                + insufficientCredit);
        
        ba.saveToFile("balance_adjustment_results.txt");

        // 7. Financial Reporting
        System.out.println("\n===== FINANCIAL REPORT =====");

        FinancialReport fr = new FinancialReport();

        YearMonth currentMonth = YearMonth.now();

        System.out.println(fr.reportToText(currentMonth));

        String reportFile = fr.saveReportToFile(currentMonth);

        System.out.println("Financial report saved to: " + reportFile);

        System.out.println("\n========================================");
        System.out.println(" System execution completed.");
        System.out.println("========================================");

    }

}

