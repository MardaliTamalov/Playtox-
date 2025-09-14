package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.Account;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@RequiredArgsConstructor
public class TransferTask implements Runnable {

    private final List<Account> accounts;
    private final AtomicInteger transactionCounter;
    private final int maxTransactions;
    private final Random random = new Random();

    @Override
    public void run() {
        while (transactionCounter.get() < maxTransactions) {
            try {
                Thread.sleep(1000 + random.nextInt(1000));

                Account from = accounts.get(random.nextInt(accounts.size()));
                Account to = accounts.get(random.nextInt(accounts.size()));

                if (from.equals(to)) continue;

                int amount = random.nextInt(1000) + 1;

                // фиксированный порядок блокировки, чтобы избежать deadlock
                Account firstLock = from.getId().compareTo(to.getId()) < 0 ? from : to;
                Account secondLock = from.equals(firstLock) ? to : from;

                synchronized (firstLock) {
                    synchronized (secondLock) {
                        if (from.getMoney() >= amount) {
                            from.setMoney(from.getMoney() - amount);
                            to.setMoney(to.getMoney() + amount);

                            int tx = transactionCounter.incrementAndGet();

                            int total = accounts.stream()
                                    .mapToInt(Account::getMoney)
                                    .sum();

                            log.info("Транзакция {} → Перевод {} с {} на {}. Балансы: {}={}, {}={}, Сумма всех счетов={}",
                                    tx,
                                    amount,
                                    from.getId(), to.getId(),
                                    from.getId(), from.getMoney(),
                                    to.getId(), to.getMoney(),
                                    total
                            );

                            if (tx >= maxTransactions) {
                                return; // завершаем выполнение
                            }
                        }
                    }
                }

            } catch (InterruptedException e) {
                log.error("Ошибка в потоке перевода", e);
                Thread.currentThread().interrupt();
            }
        }
    }
}