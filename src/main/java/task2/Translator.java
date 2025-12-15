package task2;

/**
 * Клас Translator (Перекладач) відповідає за переміщення повідомлень
 * з одного кільцевого буфера (sourceBuffer) до іншого (destinationBuffer).
 */
public class Translator implements Runnable {

    private final BlockingRingBuffer sourceBuffer;
    private final BlockingRingBuffer destinationBuffer;
    private final int id;

    /**
     * Конструктор для створення Перекладача.
     */
    public Translator(BlockingRingBuffer source, BlockingRingBuffer destination, int id) {
        this.sourceBuffer = source;
        this.destinationBuffer = destination;
        this.id = id;
    }

    /**
     * Основний метод виконання потоку.
     * Нескінченно читає, модифікує та записує повідомлення між двома буферами.
     */
    @Override
    public void run() {
        // Потік працює як демон.

        while (true) {
            try {
                // Блокуюча операція вилучення з першого буфера.
                // Якщо sourceBuffer порожній, потік чекає (wait()).
                String originalMessage = sourceBuffer.take();

                String translatedMessage = String.format("Потік №%d переклав повідомлення: \"%s\"", id, originalMessage);

                // Блокуюча операція додавання до другого буфера.
                // Якщо destinationBuffer повний, потік чекає (wait()).
                destinationBuffer.put(translatedMessage);

                Thread.sleep(50); // Імітація часу на обробку/переклад
            } catch (InterruptedException e) {
                // Обробка переривання
                Thread.currentThread().interrupt();
                System.out.println(Thread.currentThread().getName() + " interrupted.");
                return;
            }
        }
    }
}