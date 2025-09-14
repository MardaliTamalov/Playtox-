package org.example.service;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.Account;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class AccountService {

    private final int accountCount;
    private final int threadCount;
    private final int maxTransactions;

    public AccountService(int accountCount, int threadCount, int maxTransactions) {
        this.accountCount = accountCount;
        this.threadCount = threadCount;
        this.maxTransactions = maxTransactions;
    }

    public void run() {
        List<Account> accounts = createAccounts(accountCount);

        log.info("Созданы аккаунты: {}", accounts);

        AtomicInteger transactionCounter = new AtomicInteger(0);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(new TransferTask(accounts, transactionCounter, maxTransactions));
        }

        executor.shutdown();
    }

    private List<Account> createAccounts(int count) {
        List<Account> accounts = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            accounts.add(new Account("a" + i, 10000)); // вместо UUID → a1, a2, ...
        }
        return accounts;
    }
}