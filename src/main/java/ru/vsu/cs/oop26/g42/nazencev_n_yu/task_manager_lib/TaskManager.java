package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.function.Predicate;

public class TaskManager {
    private static class Node {
        Event event;
        Node next;
        Node prev;

        Node(Event event) {
            this.event = event;
        }
    }

    private Node head;
    private Node tail;

    private int size;
    private int nextId;

    /**
     * Очередь уведомлений.
     *
     * Важно:
     * фоновый поток НЕ печатает уведомления сам.
     * Он только добавляет текст сюда.
     *
     * Main потом забирает уведомления и печатает их в безопасный момент.
     */
    private final Queue<String> notificationQueue;

    public TaskManager() {
        this.head = null;
        this.tail = null;
        this.size = 0;
        this.nextId = 1;
        this.notificationQueue = new ArrayDeque<>();
    }

    public synchronized Event create(
            long startEvent,
            long endEvent,
            String description,
            RepeatMode repeatMode
    ) {
        Event event = new Event(
                nextId++,
                startEvent,
                endEvent,
                description,
                repeatMode
        );

        add(event);
        return event;
    }

    public synchronized void add(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Событие не может быть null");
        }

        if (contains(event.getId())) {
            throw new IllegalArgumentException(
                    "Событие с id=" + event.getId() + " уже существует"
            );
        }

        Node node = new Node(event);

        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }

        size++;

        if (event.getId() >= nextId) {
            nextId = event.getId() + 1;
        }
    }

    public synchronized boolean remove(int id) {
        Node current = findNode(id);

        if (current == null) {
            return false;
        }

        if (current.prev != null) {
            current.prev.next = current.next;
        } else {
            head = current.next;
        }

        if (current.next != null) {
            current.next.prev = current.prev;
        } else {
            tail = current.prev;
        }

        current.next = null;
        current.prev = null;

        size--;
        return true;
    }

    public synchronized Event find(int id) {
        Node node = findNode(id);
        return node == null ? null : node.event;
    }

    private Node findNode(int id) {
        Node current = head;

        while (current != null) {
            if (current.event.getId() == id) {
                return current;
            }

            current = current.next;
        }

        return null;
    }

    public synchronized boolean contains(int id) {
        return findNode(id) != null;
    }

    /**
     * Проверяет события.
     *
     * Этот метод можно вызывать из фонового потока.
     * Он НЕ печатает в консоль.
     */
    public synchronized void checkEvents(long currentTime) {
        Node current = head;

        while (current != null) {
            Event event = current.event;

            /*
             * Если событие повторяющееся и его текущее окно уже закончилось,
             * переносим его на ближайшее актуальное окно.
             */
            if (event.isRepeating() && currentTime > event.getEndEvent()) {
                advanceRepeatingEvent(event, currentTime);
            }

            /*
             * Если начало наступило, а уведомление ещё не показывали,
             * кладём уведомление в очередь.
             */
            if (!event.isNotified() && currentTime >= event.getStartEvent()) {
                event.setNotified(true);
                notificationQueue.add(buildNotificationText(event));
            }

            current = current.next;
        }
    }

    private void advanceRepeatingEvent(Event event, long currentTime) {
        RepeatMode repeatMode = event.getRepeatMode();

        if (repeatMode == RepeatMode.NONE) {
            return;
        }

        long interval = repeatMode.getIntervalMillis();

        if (interval <= 0) {
            return;
        }

        long duration = event.getEndEvent() - event.getStartEvent();

        /*
         * Защита от странной ситуации:
         * например, событие длится 2 часа, а повтор стоит "каждую минуту".
         *
         * Чтобы окна не накладывались, увеличиваем шаг переноса.
         */
        long step = interval;

        if (duration >= interval) {
            long count = duration / interval + 1;
            step = count * interval;
        }

        long newStart = event.getStartEvent();
        long newEnd = event.getEndEvent();

        while (newEnd < currentTime) {
            newStart += step;
            newEnd = newStart + duration;
        }

        event.setTimes(newStart, newEnd);
        event.setNotified(false);
    }

    private String buildNotificationText(Event event) {
        String repeatText = event.isRepeating()
                ? " | повтор: " + event.getRepeatMode().getTitle()
                : "";

        return String.format(
                "НАПОМИНАНИЕ: [%d] %s | идёт до %s%s",
                event.getId(),
                event.getDescription(),
                Event.formatTime(event.getEndEvent()),
                repeatText
        );
    }

    /**
     * Main вызывает этот метод после завершения ввода.
     */
    public synchronized List<String> drainNotifications() {
        List<String> result = new ArrayList<>(notificationQueue);
        notificationQueue.clear();
        return result;
    }

    public synchronized List<Event> getAllSorted() {
        List<Event> result = new ArrayList<>();

        Node current = head;

        while (current != null) {
            result.add(current.event);
            current = current.next;
        }

        result.sort(Comparator.comparingLong(Event::getStartEvent));
        return result;
    }

    public synchronized List<Event> filter(Predicate<Event> predicate) {
        List<Event> result = new ArrayList<>();

        for (Event event : getAllSorted()) {
            if (predicate.test(event)) {
                result.add(event);
            }
        }

        return result;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized boolean isEmpty() {
        return size == 0;
    }
}