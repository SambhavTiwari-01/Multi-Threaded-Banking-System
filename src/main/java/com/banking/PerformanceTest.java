
package com.banking;

import com.banking.service.TransactionService;
import com.banking.exception.BankingException;

import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PerformanceTest {

    public static void main(String[] args)
            throws InterruptedException {

        final int TOTAL_TRANSACTIONS = 50000;
        final int THREAD_COUNT = 10;

        TransactionService service = new TransactionService();

        ExecutorService executor =
                Executors.newFixedThreadPool(THREAD_COUNT);

        AtomicInteger successful = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);

        System.out.println("===== PERFORMANCE TEST STARTED =====");
        System.out.println("Total Transactions: " + TOTAL_TRANSACTIONS);
        System.out.println("Worker Threads: " + THREAD_COUNT);

        long startTime = System.nanoTime();

        for (int i = 1; i <= TOTAL_TRANSACTIONS; i++) {

            final int transactionNumber = i;

            executor.execute(() -> {

                try {

//                    String transactionId =
//                            "PERF_TXN_" + transactionNumber;
//                    String transactionId = "PERF_DIAG_" + transactionNumber;
//                    String transactionId =
//                            "PERF_DIAG5000_" + transactionNumber;
                    String transactionId =
                            "PERF_50000_" + transactionNumber;

                    service.deposit(
                            transactionId,
                            "PERF_ACC_01",
                            new BigDecimal("1.00")
                    );

                    successful.incrementAndGet();

                } catch (Exception e) {

                    failed.incrementAndGet();

                    System.out.println(
                            "Transaction " + transactionNumber +
                                    " failed!"
                    );

                    e.printStackTrace();
                }
            });
        }

        executor.shutdown();

        boolean completed =
                executor.awaitTermination(30, TimeUnit.MINUTES);

        if (!completed) {
            System.out.println("Test timed out. Requesting shutdown...");
            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.MINUTES);
        }

        long endTime = System.nanoTime();

        double executionTime =
                (endTime - startTime) / 1_000_000_000.0;

        double tps =
                successful.get() / executionTime;

        double successRate =
                (successful.get() * 100.0) / TOTAL_TRANSACTIONS;

        System.out.println("\n===== PERFORMANCE TEST RESULTS =====");

        System.out.println("Total Transactions: " + TOTAL_TRANSACTIONS);
        System.out.println("Successful: " + successful.get());
        System.out.println("Failed: " + failed.get());

        System.out.printf(
                "Execution Time: %.2f seconds%n",
                executionTime
        );

        System.out.printf(
                "Transactions Per Second: %.2f%n",
                tps
        );

        System.out.printf(
                "Success Rate: %.2f%%%n",
                successRate
        );

        System.out.println("Test completed normally: " + completed);
        System.out.println("===== PERFORMANCE TEST FINISHED =====");
    }
}
