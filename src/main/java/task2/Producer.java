package task2;

/**
 * Клас Producer (Виробник) відповідає за генерацію повідомлень
 * і потокобезпечне додавання їх у кільцевий буфер.
 */
public class Producer implements Runnable {
    private final BlockingRingBuffer buffer;
    private final int id;
    private int messageCount = 0;

    /**
     * Конструктор для створення Виробника.
     */
    public Producer(BlockingRingBuffer buffer, int id) {
        this.buffer = buffer;
        this.id = id;
    }

    /**
     * Основний метод виконання потоку.
     * Нескінченно генерує повідомлення та додає їх у буфер.
     */
    @Override
    public void run() {

        while (true) {
            try {
                String message = String.format("Потік №%d згенерував повідомлення #%d", id, ++messageCount);

                // Блокуюча операція додавання
                // Якщо буфер повний, потік буде чекати (wait())
                buffer.put(message);

                // Імітація часу на генерацію наступного повідомлення
                Thread.sleep(100 + (id * 10));
            } catch (InterruptedException e) {
                // Обробка переривання (наприклад, при зупинці програми)
                Thread.currentThread().interrupt();
                System.out.println(Thread.currentThread().getName() + " interrupted.");
                return;
            }
        }
    }
}