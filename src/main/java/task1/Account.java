package task1;

/**
 * Клас, що представляє банківський рахунок.
 * Методи не є synchronized, оскільки потокобезпека забезпечується
 * зовнішнім блокуванням у Bank.transfer().
 */
public class Account {
    private final long id;
    private int balance;

    public Account(long id, int initialBalance) {
        this.id = id;
        this.balance = initialBalance;
    }

    public long getId() {
        return id;
    }

    public int getBalance() {
        return balance;
    }

    public void withdraw(int amount) {
        if (balance < amount) {
            throw new IllegalArgumentException("Insufficient funds on account " + id);
        }
        balance -= amount;
    }

    public void deposit(int amount) {
        balance += amount;
    }
}