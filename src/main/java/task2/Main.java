package task2;

public class Main {
    private static final int MESSAGE_LIMIT = 100;

    public static void main(String[] args) throws InterruptedException {
        // Створення двох буферів
        BlockingRingBuffer buffer1 = new BlockingRingBuffer(5);
        BlockingRingBuffer buffer2 = new BlockingRingBuffer(7);

        System.out.println("--- Запуск 5 Виробників та 2 Перекладачів ---");

        // Запуск 5 потоків-виробників
        for (int i = 1; i <= 5; i++) {
            Thread producerThread = new Thread(new Producer(buffer1, i));
            producerThread.setName("Producer-" + i);
            producerThread.setDaemon(true);
            producerThread.start();
        }

        // Запуск 2 потоків-перекладачів
        for (int i = 1; i <= 2; i++) {
            Thread translatorThread = new Thread(new Translator(buffer1, buffer2, i));
            translatorThread.setName("Translator-" + i);
            translatorThread.setDaemon(true);
            translatorThread.start();
        }

        Thread.sleep(100);

        // Основний потік (Споживач)
        System.out.println("--- Основний потік починає вичитувати " + MESSAGE_LIMIT + " повідомлень з Буфера 2 ---");
        int consumedCount = 0;

        long startTime = System.currentTimeMillis();

        while (consumedCount < MESSAGE_LIMIT) {
            String message = buffer2.take();
            consumedCount++;
            System.out.printf("Consumed #%d: %s%n", consumedCount, message);
        }

        long endTime = System.currentTimeMillis();

        System.out.println("\n------------------------------------------");
        System.out.println("УСПІХ: Вичитано " + MESSAGE_LIMIT + " повідомлень.");
        System.out.printf("Час виконання: %.2f с%n", (endTime - startTime) / 1000.0);
        // Програма завершиться автоматично, оскільки всі потоки-демони.
    }
}