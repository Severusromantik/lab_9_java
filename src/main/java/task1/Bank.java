package task1;

/**
 * Клас банку з потокобезпечним методом переказу.
 */
public class Bank {

    /**
     * Потокобезпечний переказ коштів з одного рахунку на інший.
     * Забезпечує атомарність та уникнення deadlock-ів.
     */
    public void transfer(Account from, Account to, int amount) {
        // Немає сенсу переказувати гроші самому собі
        if (from.getId() == to.getId()) {
            return;
        }

        // Встановлення порядку блокування
        // Блокуємо рахунок з меншим ID першим, щоб уникнути deadlock.
        final Account firstLock;
        final Account secondLock;

        if (from.getId() < to.getId()) {
            firstLock = from;
            secondLock = to;
        } else {
            firstLock = to;
            secondLock = from;
        }

        // Вкладене блокування
        // Блокування першого рахунку
        synchronized (firstLock) {
            // Блокування другого рахунку
            synchronized (secondLock) {

                // тут виконується атомарна операція
                try {
                    // Перевірка суми (умова, що сума на рахунку не може бути від'ємною)
                    if (from.getBalance() >= amount) {
                        from.withdraw(amount);
                        to.deposit(amount);
                    }
                } catch (IllegalArgumentException e) {
                    // Ігноруємо помилку для завершення транзакцій, коректно відхиляючи ті, на яких не вистачає коштів
                }
            }
        }
    }
}