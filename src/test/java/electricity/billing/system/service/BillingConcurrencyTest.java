package electricity.billing.system.service;

import electricity.billing.system.TestDatabaseHelper;
import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.exception.DuplicateBillException;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BillingConcurrencyTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.initFreshSchema("ebs_concurrency_test");
    }

    @Test
    void tenConcurrentBillRequestsCreateExactlyOneBill() throws Exception {
        new CustomerDAO().addWithLoginAccount(
                new Customer("Concurrency User", "500001", "Block A", "Noida", "UP", "c@test.com", "9876543210"));
        new MeterDAO().add(new Meter("500001", "Outside", "Smart Meter", "011", "Industrial", 30));

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        AtomicInteger created = new AtomicInteger();
        AtomicInteger duplicates = new AtomicInteger();
        AtomicInteger unexpected = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    new BillingService().generateBill("500001", "May", 200);
                    created.incrementAndGet();
                } catch (DuplicateBillException e) {
                    duplicates.incrementAndGet();
                } catch (Exception e) {
                    unexpected.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS));
        pool.shutdown();

        assertEquals(1, created.get(), "Exactly one thread must create the bill");
        assertEquals(threads - 1, duplicates.get(), "All other threads must hit DuplicateBillException");
        assertEquals(0, unexpected.get(), "No unexpected errors should occur");
        assertEquals(1, new BillDAO().findByMeter("500001").size());
    }
}