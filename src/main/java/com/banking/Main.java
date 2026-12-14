
// =========== CODE FOR TESTING THE TRANSACTION VALIDATION ==============

//package com.banking;
//
//import com.banking.service.TransactionService;
//import com.banking.exception.BankingException;
//
//import java.math.BigDecimal;
//
//public class Main {
//
//    public static void main(String[] args) {
//
//        TransactionService service = new TransactionService();
//
//        System.out.println("==>> DAY 8: VALIDATION TESTING <<===");
//
//        // Test 1: For Zero amount
//        test("Test 1 - Zero amount", () ->
//                service.deposit("DAY8-TEST-01", "ACC1001",
//                        BigDecimal.ZERO));
//
//        // Test 2:For  Negative amount
//        test("Test 2 - Negative amount", () ->
//                service.deposit("DAY8-TEST-02", "ACC1001",
//                        new BigDecimal("-100")));
//
//        // Test 3: For More than 2 decimal places
//        test("Test 3 - Invalid decimal precision", () ->
//                service.deposit("DAY8-TEST-03", "ACC1001",
//                        new BigDecimal("100.123")));
//
//        // Test 4: for Transaction ID exceeding 64 characters
//        test("Test 4 - Invalid transaction ID", () ->
//                service.deposit("T".repeat(65), "ACC1001",
//                        new BigDecimal("100")));
//
//        // Test 5: For Invalid account number
//        test("Test 5 - Invalid account", () ->
//                service.withdraw("DAY8-TEST-05", "INVALID_ACC",
//                        new BigDecimal("100")));
//
//        // Test 6: Test to Transfer to the same account
//        test("Test 6 - Same source and destination", () ->
//                service.transfer("DAY8-TEST-06", "ACC1001",
//                        "ACC1001", new BigDecimal("100")));
//
//        // Test 7: For Insufficient balance
//        test("Test 7 - Insufficient balance", () ->
//                service.withdraw("DAY8-TEST-07", "ACC1001",
//                        new BigDecimal("9999999999999.99")));
//
//        System.out.println("\n<<< TESTING COMPLETED >>>");
//    }
//
//    private static void test(String testName, TestOperation operation) {
//
//        System.out.println("\n" + testName);
//
//        try {
//            operation.execute();
//            System.out.println("Unexpected success!");
//
//        } catch (BankingException e) {
//            System.out.println("Correctly rejected: " + e.getMessage());
//        }
//    }
//
//    @FunctionalInterface
//    interface TestOperation {
//        void execute() throws BankingException;
//    }
//}






//package com.banking;
//
//import com.banking.service.TransactionService;
//import com.banking.exception.BankingException;
//import java.math.BigDecimal;
//
//public class Main {
//
//    public static void main(String[] args) {
//
//        TransactionService service = new TransactionService();
//
//        try {
////            service.deposit(
////                    "TXN1002",
////                    "ACC2004",
////                    new BigDecimal("5000.00")
////            );
////            service.withdraw(
////                    "TXN10004",
////                    "ACC1001",
////                    new BigDecimal("7000.00")
////            );
////            transactionService.transfer(
////                    "TXN10009",
////                    "ACC2004",
////                    "ACC1001",
////                    new BigDecimal("5000.00")
////            );
////            service.deposit(
////                    "TXN_DAY9_AUDIT_001",
////                    "ACC1001",
////                    new BigDecimal("1000.00")
////            service.withdraw(
////                    "TXN_DAY9_AUDIT_002",
////                    "ACC1001",
////                    new BigDecimal("500.00")
//             service.transfer(
//                    "TXN_DAY9_AUDIT_004",
//                    "ACC1001",
//                    "ACC2004",
//                    new BigDecimal("1000.00")
//             );
//
//        } catch (BankingException e) {
//            System.out.println("Deposit failed: " + e.getMessage());
//        }
//    }
//}



//package com.banking;
//
//import com.banking.service.TransactionService;
//import com.banking.exception.BankingException;
//
//import java.math.BigDecimal;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.TimeUnit;
//
//public class Main {
//
//    public static void main(String[] args) {
//
//        TransactionService service = new TransactionService();
//
//        // Create a thread pool with 3 worker threads
//        ExecutorService executor =
//                Executors.newFixedThreadPool(3);
//
//        System.out.println("==>> BANKING SYSTEM STARTED <<==");
//
//        // Task 1: Deposit
//        executor.submit(() -> {
//            try {
//                System.out.println(
//                        "Deposit executing on: "
//                                + Thread.currentThread().getName());
//
//                service.deposit(
//                        "TXN_DAY11_MT_001",
//                        "ACC1001",
//                        new BigDecimal("1000.00")
//                );
//
//            } catch (BankingException e) {
//                System.out.println(
//                        "Deposit failed: " + e.getMessage());
//            }
//        });
//
//        // Task 2: Withdrawal
//        executor.submit(() -> {
//            try {
//                System.out.println(
//                        "Withdrawal executing on: "
//                                + Thread.currentThread().getName());
//
//                service.withdraw(
//                        "TXN_DAY11_MT_002",
//                        "ACC2004",
//                        new BigDecimal("100.00")
//                );
//
//            } catch (BankingException e) {
//                System.out.println(
//                        "Withdrawal failed: " + e.getMessage());
//            }
//        });
//
//        // Task 3: Fund Transfer
//        executor.submit(() -> {
//            try {
//                System.out.println(
//                        "Transfer executing on: "
//                                + Thread.currentThread().getName());
//
//                service.transfer(
//                        "TXN_DAY11_MT_003",
//                        "ACC3001",
//                        "ACC1002",
//                        new BigDecimal("100.00")
//                );
//
//            } catch (BankingException e) {
//                System.out.println(
//                        "Transfer failed: " + e.getMessage());
//            }
//        });
//
//        // Stop accepting new tasks
//        executor.shutdown();
//
//        try {
//
//            // Wait for submitted tasks to finish
//            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
//                executor.shutdownNow();
//            }
//
//        } catch (InterruptedException e) {
//
//            executor.shutdownNow();
//            Thread.currentThread().interrupt();
//
//            System.out.println("Execution interrupted!");
//        }
//
//        System.out.println("==>> ALL TASKS COMPLETED <<==");
//    }
//}



package com.banking;

import com.banking.service.TransactionService;
import com.banking.exception.BankingException;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        TransactionService service = new TransactionService();

        int numberOfTransactions = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        System.out.println(
                "== CONCURRENCY TEST STARTED =="
        );

        for (int i = 1; i <= numberOfTransactions; i++) {

            final int transactionNumber = i;

            executor.submit(() -> {

                String transactionId =
                        "TXN_DAY12_LOCK_" + transactionNumber;

                try {

                    System.out.println(
                            transactionId +
                                    " executing on " +
                                    Thread.currentThread().getName()
                    );

                    service.withdraw(
                            transactionId,
                            "ACC2004",
                            new BigDecimal("1000.00")
                    );

                } catch (BankingException e) {

                    System.out.println(
                            transactionId +
                                    " failed: " + e.getMessage()
                    );
                }
            });
        }

        executor.shutdown();

        try {

            if (!executor.awaitTermination(
                    60, TimeUnit.SECONDS)) {

                executor.shutdownNow();
                System.out.println("Execution timed out!");

            }

        } catch (InterruptedException e) {

            executor.shutdownNow();
            Thread.currentThread().interrupt();

            System.out.println("Execution interrupted!");
        }

        System.out.println(
                "== CONCURRENCY TEST COMPLETED =="
        );
    }
}



