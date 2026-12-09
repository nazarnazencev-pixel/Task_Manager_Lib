package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

public class Reminder {

    public interface Listener {
        void onEvent(Event event);
    }

    private final TaskManager manager;
    private final long intervalMillis;
    private final Listener listener;
    private Thread thread;
    private volatile boolean running;

    public Reminder(TaskManager manager, long intervalMillis, Listener listener) {
        if (manager == null || listener == null) {
            throw new IllegalArgumentException("manager и listener не могут быть null");
        }
        if (intervalMillis <= 0) {
            throw new IllegalArgumentException("Интервал должен быть положительным");
        }
        this.manager = manager;
        this.intervalMillis = intervalMillis;
        this.listener = listener;
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        thread = new Thread(this::loop, "reminder-thread");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    private void loop() {
        while (running) {
            Event[] due = manager.checkEvents(System.currentTimeMillis());
            for (Event event : due) {
                listener.onEvent(event);
            }
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}