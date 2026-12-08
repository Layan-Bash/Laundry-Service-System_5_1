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

/**
 * Runs the Financial Reporting function with sample data.
 * Used for the "application is running" screenshot and the output file.
 */
public class FinancialReportDemo {

    public static void main(String[] args) {

        // Sample customers
        DataStore.customers.add(new Customer(1, "Sara", "0501111111", 0));
        DataStore.customers.add(new Customer(2, "Noura", "0502222222", 0));
        DataStore.customers.add(new Customer(3, "Reem", "0503333333", 0));

        // Sample services (from White Phil price list)
        DataStore.services.add(new Service(101, "Thobe", "Men", "Wash & Iron", 4));
        DataStore.services.add(new Service(102, "Abaya", "Women", "Wash & Iron", 10));
        DataStore.services.add(new Service(103, "Double blanket", "Home", "Wash Only", 20));

        // Prepaid subscription: pay 100, get 120 credit, valid 3 months
        DataStore.subscriptions.add(new Subscription(1, 2, LocalDate.now(),
                100, 120, LocalDate.now().plusMonths(3)));

        // Create orders through Order Processing (real flow)
        OrderProcessing op = new OrderProcessing();
        LocalDate pickup = LocalDate.now().plusDays(2);

        List<OrderDetail> d1 = new ArrayList<>();
        d1.add(new OrderDetail(101, 5, 0));          // 5 thobes = 20
        op.createOrder(1, d1, PaymentMethod.DIRECT, OrderType.NORMAL, pickup);

        List<OrderDetail> d2 = new ArrayList<>();
        d2.add(new OrderDetail(102, 3, 0));          // 3 abayas = 30
        op.createOrder(2, d2, PaymentMethod.SUBSCRIPTION, OrderType.NORMAL, pickup);

        List<OrderDetail> d3 = new ArrayList<>();
        d3.add(new OrderDetail(103, 2, 0));          // 2 blankets = 40
        op.createOrder(3, d3, PaymentMethod.DEBT, OrderType.URGENT, pickup);

        // Generate and save the report
        FinancialReport fr = new FinancialReport();
        YearMonth thisMonth = YearMonth.now();

        System.out.println(fr.reportToText(thisMonth));

        String file = fr.saveReportToFile(thisMonth);
        System.out.println("Report saved to: " + file);
    }

}
