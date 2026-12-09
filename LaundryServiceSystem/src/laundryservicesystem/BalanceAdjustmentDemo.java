/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author alhar
 */
package laundryservicesystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;

/**
 * @author alhar
 */
public class BalanceAdjustmentDemo {

    public static void main(String[] args) {

        Customer sara = new Customer(1, "Sara", "0501111111", 0);
        Customer noura = new Customer(2, "Noura", "0502222222", 0);
        Customer reem = new Customer(3, "Reem", "0503333333", -40);
        DataStore.customers.add(sara);
        DataStore.customers.add(noura);
        DataStore.customers.add(reem);

        Subscription sub = new Subscription(1, 1, LocalDate.now(), 100, 100,
                LocalDate.now().plusMonths(3));
        DataStore.subscriptions.add(sub);

        BalanceAdjustment ba = new BalanceAdjustment();

        System.out.println("===== Automated Balance Adjustment =====");

        boolean ok = ba.adjustBalance(1, 30, PaymentMethod.DIRECT);
        System.out.println("Sara pays 30 SAR directly: " + ok
                + " | balance = " + sara.getAccountBalance());

        ok = ba.adjustBalance(1, 40, PaymentMethod.SUBSCRIPTION);
        System.out.println("Sara pays 40 SAR by subscription: " + ok
                + " | credit left = " + sub.getCreditBalance());

        ok = ba.adjustBalance(1, 500, PaymentMethod.SUBSCRIPTION);
        System.out.println("Sara pays 500 SAR by subscription: " + ok
                + " (insufficient credit) | credit = " + sub.getCreditBalance());

        ok = ba.adjustBalance(2, 70, PaymentMethod.DEBT);
        System.out.println("Noura pays 70 SAR by debt: " + ok
                + " | balance = " + noura.getAccountBalance());

        ok = ba.adjustBalance(3, 20, PaymentMethod.DIRECT);
        System.out.println("Reem (balance -40) tries to order: " + ok
                + " (blocked) | balance = " + reem.getAccountBalance());

        try (PrintWriter out = new PrintWriter("balance_adjustment_results.txt")) {
            out.println("Sara balance: " + sara.getAccountBalance());
            out.println("Sara subscription credit: " + sub.getCreditBalance());
            out.println("Noura balance: " + noura.getAccountBalance());
            out.println("Reem balance: " + reem.getAccountBalance());
        } catch (IOException e) {
            System.out.println("Could not write file: " + e.getMessage());
        }
    }
}