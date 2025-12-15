package task1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class Main {
    private static final int NUM_ACCOUNTS = 100;
    private static final int NUM_THREADS = 5000;
    private static final int INITIAL_MAX_BALANCE = 1000;
    private static final Random RANDOM = new Random();

    public static void main(String[] args) throws InterruptedException {
        // Створення рахунків
        List<Account> accounts = createAccounts();
        Bank bank = new Bank();

        // Підрахунок початкової суми
        long initialTotal = calculateTotalBalance(accounts);
        System.out.println("Початкова загальна сума в банку: " + initialTotal);

        // Запуск паралельних переказів
        ExecutorService executor = Executors.newFixedThreadPool(100); // Пул потоків для виконання завдань

        for (int i = 0; i < NUM_THREADS; i++) {
            executor.submit(() -> {
                // Випадковий вибір рахунків і суми
                Account from = accounts.get(RANDOM.nextInt(NUM_ACCOUNTS));
                Account to = accounts.get(RANDOM.nextInt(NUM_ACCOUNTS));
                int amount = RANDOM.nextInt(500) + 1; // Випадкова сума від 1 до 500

                bank.transfer(from, to, amount);
            });
        }

        // Дочекатися закінчення переказів
        executor.shutdown();
        System.out.println("Очікування завершення всіх транзакцій...");

        if (executor.awaitTermination(60, TimeUnit.SECONDS)) {
            // Підрахунок кінцевої суми та порівняння
            long finalTotal = calculateTotalBalance(accounts);
            System.out.println("------------------------------------------");
            System.out.println("Кінцева загальна сума в банку: " + finalTotal);

            if (initialTotal == finalTotal) {
                System.out.println("УСПІХ! Сума грошей до переказів і після збігається.");
            } else {
                System.err.println("ПОМИЛКА! Суми не збігаються. Початкова: " + initialTotal + ", Кінцева: " + finalTotal);
            }
        } else {
            System.err.println("ПОМИЛКА! Час очікування закінчився. Не всі потоки завершилися.");
        }
    }

    private static List<Account> createAccounts() {
        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < NUM_ACCOUNTS; i++) {
            int initialBalance = RANDOM.nextInt(INITIAL_MAX_BALANCE) + 100; // Баланс від 100 до 1100
            accounts.add(new Account(i, initialBalance));
        }
        return accounts;
    }

    private static long calculateTotalBalance(List<Account> accounts) {
        long total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }
}