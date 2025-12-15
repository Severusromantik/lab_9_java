package task2;

/**
 * Потокобезпечна реалізація кільцевого буфера.
 * Використовує synchronized та wait/notifyAll для реалізації блокуючої поведінки.
 */
public class BlockingRingBuffer {
    private final String[] buffer;
    private int head = 0;
    private int tail = 0;
    private int count = 0;
    private final int capacity;

    public BlockingRingBuffer(int capacity) {
        this.capacity = capacity;
        this.buffer = new String[capacity];
    }

    /**
     * Додає елемент у буфер. Блокує потік, якщо буфер повний.
     */
    public synchronized void put(String item) throws InterruptedException {
        // Умова, якщо буфер повний
        while (count == capacity) {
            System.out.println("Буфер повний. " + Thread.currentThread().getName() + " чекає на місце.");
            wait(); // Звільняємо монітор і чекаємо, доки хтось витягне дані.
        }

        // Операція додавання
        buffer[tail] = item;
        tail = (tail + 1) % capacity;
        count++;

        // Повідомляємо потоки, які можуть чекати на дані (на take), що буфер більше не порожній.
        notifyAll();
    }

    /**
     * Вилучає елемент із буфера. Блокує потік, якщо буфер порожній.
     */
    public synchronized String take() throws InterruptedException {
        // Умова, якщо буфер порожній
        while (count == 0) {
            System.out.println("Буфер порожній. " + Thread.currentThread().getName() + " чекає на дані.");
            wait(); // Звільняємо монітор і чекаємо, доки хтось додасть дані.
        }

        // Операція вилучення
        String item = buffer[head];
        buffer[head] = null;
        head = (head + 1) % capacity;
        count--;

        // Повідомляємо потоки, які можуть чекати на місце (на put), що буфер більше не повний.
        notifyAll();

        return item;
    }
}