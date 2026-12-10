/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class FinancialReportTest {

    private FinancialReport financialReport;
    private final YearMonth DECEMBER = YearMonth.of(2026, 12);

    // Adds an order directly to DataStore with a fixed date
    private void addOrder(int id, int customerId, double amount,
            PaymentMethod method, LocalDate date) {
        DataStore.orders.add(new Order(
                id, customerId, date, amount, "Pending", method,
                date.plusDays(2), OrderType.NORMAL,
                new ArrayList<OrderDetail>()
        ));
    }

    @Before
    public void setUp() {
        // Clear previous test data
        DataStore.customers.clear();
        DataStore.services.clear();
        DataStore.orders.clear();
        DataStore.orderDetails.clear();
        DataStore.subscriptions.clear();
        DataStore.nextOrderId = 1;

        // Customers: one with no debt, two with debt
        DataStore.customers.add(new Customer(1, "Sara", "0501111111", 0));
        DataStore.customers.add(new Customer(2, "Noura", "0502222222", -35));
        DataStore.customers.add(new Customer(3, "Reem", "0503333333", -120));

        // December 2026 orders
        addOrder(1, 1, 40, PaymentMethod.DIRECT, LocalDate.of(2026, 12, 1));
        addOrder(2, 1, 25.5, PaymentMethod.DIRECT, LocalDate.of(2026, 12, 15));
        addOrder(3, 1, 30, PaymentMethod.SUBSCRIPTION, LocalDate.of(2026, 12, 5));
        addOrder(4, 2, 35, PaymentMethod.DEBT, LocalDate.of(2026, 12, 6));
        addOrder(5, 3, 120, PaymentMethod.DEBT, LocalDate.of(2026, 12, 31));

        // November 2026 order (must NOT be counted in December)
        addOrder(6, 1, 100, PaymentMethod.DIRECT, LocalDate.of(2026, 11, 30));
        
        DataStore.subscriptions.add(new Subscription(
                1, 1,
                LocalDate.of(2026, 12, 10),
                200, 200,
                LocalDate.of(2027, 3, 10)
        ));

        financialReport = new FinancialReport();
    }

    @After
    public void tearDown() {
        new File("financial_report_" + DECEMBER + ".txt").delete();
    }

// Test 1: Direct income of the month
    @Test
    public void testDirectIncome() {
        MonthlyReport report = financialReport.generateMonthlyReport(DECEMBER);

        assertNotNull(report);
        assertEquals(65.5, report.getDirectIncome(), 0.01);
    }

// Test 2: Subscription income of the month
    @Test
    public void testSubscriptionIncome() {
        MonthlyReport report
                = financialReport.generateMonthlyReport(DECEMBER);

        assertEquals(200.0, report.getSubscriptionIncome(), 0.01);
    }

// Test 3: Debt recorded during the month
    @Test
    public void testDebtRecorded() {
        MonthlyReport report = financialReport.generateMonthlyReport(DECEMBER);

        assertEquals(155.0, report.getDebtRecorded(), 0.01);
    }

// Test 4: Orders from another month are not counted
    @Test
    public void testOtherMonthNotCounted() {
        MonthlyReport november
                = financialReport.generateMonthlyReport(YearMonth.of(2026, 11));

        assertEquals(100.0, november.getDirectIncome(), 0.01);
        assertEquals(0.0, november.getSubscriptionIncome(), 0.01);
        assertEquals(0.0, november.getDebtRecorded(), 0.01);
    }

// Test 5: Month with no orders gives zero income
    @Test
    public void testMonthWithNoOrders() {
        MonthlyReport report
                = financialReport.generateMonthlyReport(YearMonth.of(2027, 1));

        assertNotNull(report);
        assertEquals(0.0, report.getDirectIncome(), 0.01);
        assertEquals(0.0, report.getSubscriptionIncome(), 0.01);
        assertEquals(0.0, report.getDebtRecorded(), 0.01);
    }

// Test 6: Total unpaid debt of all customers
    @Test
    public void testTotalUnpaidDebt() {
        MonthlyReport report = financialReport.generateMonthlyReport(DECEMBER);

        assertEquals(155.0, report.getTotalUnpaidDebt(), 0.01);
    }

// Test 7: List of customers with debt (largest debt first)
    @Test
    public void testCustomersWithDebtList() {
        List<Customer> debtors = financialReport.getCustomersWithDebt();

        assertEquals(2, debtors.size());
        assertEquals("Reem", debtors.get(0).getName());
        assertEquals("Noura", debtors.get(1).getName());
    }

// Test 8: No customers with debt
    @Test
    public void testNoDebts() {
        DataStore.customers.get(1).setAccountBalance(0);
        DataStore.customers.get(2).setAccountBalance(10);

        assertTrue(financialReport.getCustomersWithDebt().isEmpty());
        assertEquals(0.0,
                financialReport.generateMonthlyReport(DECEMBER).getTotalUnpaidDebt(), 0.01);
        assertTrue(financialReport.trackUnpaidDebts().contains("No unpaid debts"));
    }

// Test 9: Null month is rejected
    @Test
    public void testNullMonth() {
        assertNull(financialReport.generateMonthlyReport(null));
        assertNull(financialReport.saveReportToFile(null));
    }

// Test 10: Report output file is created
    @Test
    public void testReportFileCreated() {
        String fileName = financialReport.saveReportToFile(DECEMBER);

        assertNotNull(fileName);
        File file = new File(fileName);
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }
   
    // Test 11: Debt is not included in total collected income
    @Test
    public void testDebtNotIncludedInCollectedIncome() {
        String reportText = financialReport.reportToText(DECEMBER);

        assertTrue(reportText.contains("Total Collected Income"));
        assertTrue(reportText.contains("265.50 SAR"));

        assertTrue(reportText.contains("Debt Recorded"));
        assertTrue(reportText.contains("155.00 SAR"));
    }
    
    // Test 12: Subscription purchased in December is not counted in January
    @Test
    public void testSubscriptionIncomeNotCountedInNextMonth() {
        MonthlyReport report = financialReport.generateMonthlyReport(
                YearMonth.of(2027, 1)
        );

        assertEquals(0.0, report.getSubscriptionIncome(), 0.01);
    }
    
    // Test 13: Report contains all required financial sections
    @Test
    public void testReportContainsRequiredSections() {
        String reportText = financialReport.reportToText(DECEMBER);

        assertTrue(reportText.contains("COLLECTED INCOME BY PAYMENT METHOD"));
        assertTrue(reportText.contains("DEBT RECORDED DURING THE MONTH"));
        assertTrue(reportText.contains("CURRENT UNPAID DEBTS"));
        assertTrue(reportText.contains("Total Unpaid Debt"));
        assertTrue(reportText.contains("Reem"));
        assertTrue(reportText.contains("Noura"));
    }

}
