package com.laiyb.ewallet;

import com.laiyb.ewallet.auth.AuthRequest;
import com.laiyb.ewallet.auth.AuthService;
import com.laiyb.ewallet.transaction.TransactionService;
import com.laiyb.ewallet.user.UserRepository;
import com.laiyb.ewallet.wallet.InsufficientBalanceException;
import com.laiyb.ewallet.wallet.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ConcurrentTransferTest {
    @Autowired
    AuthService auth;
    @Autowired
    TransactionService service;
    @Autowired
    UserRepository users;
    @Autowired
    WalletRepository wallets;

    final AtomicInteger succeeded = new AtomicInteger();
    final AtomicInteger rejected = new AtomicInteger();
    final Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

    @Test
    void cannotSpendMoreThanTheBalance() {
        String lai = newUser("lai", "100.00");
        String ali = newUser("ali", null);
        Long laiId = idOf(lai);

        runAtOnce(100, () -> service.transfer(laiId, ali, new BigDecimal("10.00")));

        System.out.printf("succeeded=%d rejected=%d unexpected=%d lai=%s ali=%s%n",
                succeeded.get(), rejected.get(), unexpected.size(), balanceOf(lai), balanceOf(ali));
        assertThat(unexpected).isEmpty();
        assertThat(succeeded.get()).isEqualTo(10);
        assertThat(balanceOf(lai)).isEqualByComparingTo("0");
        assertThat(balanceOf(ali)).isEqualByComparingTo("100");
    }

    @Test
    void payingEachOtherDoesNotDeadlock() {
        String lai = newUser("lai", "1000.00");
        String ali = newUser("ali", "1000.00");
        Long laiId = idOf(lai);
        Long aliId = idOf(ali);

        runAtOnce(50,
                () -> service.transfer(laiId, ali, new BigDecimal("1.00")),
                () -> service.transfer(aliId, lai, new BigDecimal("1.00")));

        assertThat(unexpected).isEmpty();
        assertThat(balanceOf(lai).add(balanceOf(ali))).isEqualByComparingTo("2000");
    }

    // Starts every task at the same moment and waits for all of them
    void runAtOnce(int times, Runnable... tasks) {
        CountDownLatch start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(times * tasks.length)) {
            for (int i = 0; i < times; i++) {
                for (Runnable task : tasks) {
                    pool.submit(() -> {
                        try {
                            start.await();
                            task.run();
                            succeeded.incrementAndGet();
                        } catch (InsufficientBalanceException e) {
                            rejected.incrementAndGet();
                        } catch (Exception e) {
                            unexpected.add(e);
                        }
                    });
                }
            }
            start.countDown();
        }
    }

    String newUser(String name, String topUp) {
        String email = name + "-" + UUID.randomUUID() + "@test.com";
        auth.register(new AuthRequest(email, "password123"));
        if (topUp != null) service.topUp(idOf(email), new BigDecimal(topUp));
        return email;
    }

    Long idOf(String email) { return users.findByEmail(email).orElseThrow().getId(); }

    BigDecimal balanceOf(String email) {
        return wallets.findByUserId(idOf(email)).orElseThrow().getBalance();
    }
}
