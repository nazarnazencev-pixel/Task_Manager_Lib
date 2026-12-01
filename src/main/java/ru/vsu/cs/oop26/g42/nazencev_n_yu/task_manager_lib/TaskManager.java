package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;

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

    // сюда фоновый поток складывает текст, печатает его потом main
    private final StringBuilder pending;

    public TaskManager() {
        head = null;
        tail = null;
        size = 0;
        nextId = 1;
        pending = new StringBuilder();
    }

    public synchronized Event create(long start, long end,
                                     String description, RepeatMode mode) {
        Event event = new Event(nextId++, start, end, description, mode);
        add(event);
        return event;
    }

    public synchronized void add(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Событие не может быть null");
        }
        if (contains(event.getId())) {
            throw new IllegalArgumentException(
                    "Событие с id=" + event.getId() + " уже существует");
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

    // вызывается из фонового потока, в консоль не пишет
    public synchronized void checkEvents(long now) {
        Node current = head;
        while (current != null) {
            Event event = current.event;

            if (event.isRepeating() && now > event.getEndEvent()) {
                advance(event, now);
            }

            if (!event.isNotified() && now >= event.getStartEvent()) {
                event.setNotified(true);
                pending.append("Напоминание: [")
                        .append(event.getId()).append("] ")
                        .append(event.getDescription())
                        .append(" | идёт до ")
                        .append(Event.formatTime(event.getEndEvent()));
                if (event.isRepeating()) {
                    pending.append(" | повтор: ").append(event.getRepeatMode().getTitle());
                }
                pending.append('\n');
            }

            current = current.next;
        }
    }

    // переносим окно события на ближайший повтор, который ещё не закончился
    private void advance(Event event, long now) {
        LocalDateTime start = Event.toDateTime(event.getStartEvent());
        LocalDateTime end = Event.toDateTime(event.getEndEvent());

        // если программу долго не запускали, повторов может накопиться много
        int guard = 0;
        while (Event.toMillis(end) < now && guard < 100000) {
            start = plusInterval(start, event.getRepeatMode());
            end = plusInterval(end, event.getRepeatMode());
            guard++;
        }

        event.setTimes(Event.toMillis(start), Event.toMillis(end));
        event.setNotified(false);
    }

    private LocalDateTime plusInterval(LocalDateTime time, RepeatMode mode) {
        switch (mode) {
            case MINUTELY:
                return time.plusMinutes(1);
            case HOURLY:
                return time.plusHours(1);
            case DAILY:
                return time.plusDays(1);
            default:
                return time;
        }
    }

    public synchronized String takeNotifications() {
        if (pending.length() == 0) {
            return "";
        }
        String text = pending.toString();
        pending.setLength(0);
        return text;
    }

    // сортировка вставкой, событий обычно немного
    public synchronized Event[] getAllSorted() {
        Event[] array = toArray();
        for (int i = 1; i < array.length; i++) {
            Event key = array[i];
            int j = i - 1;
            while (j >= 0 && array[j].getStartEvent() > key.getStartEvent()) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
        return array;
    }

    // 0 - все, 1 - предстоящие, 2 - идут сейчас,
    // 3 - завершённые, 4 - повторяющиеся, 5 - на сегодня
    public synchronized Event[] filter(int filterCode, long now) {
        Event[] all = getAllSorted();
        Event[] buffer = new Event[all.length];
        int count = 0;

        for (int i = 0; i < all.length; i++) {
            if (matches(all[i], filterCode, now)) {
                buffer[count++] = all[i];
            }
        }

        Event[] result = new Event[count];
        for (int i = 0; i < count; i++) {
            result[i] = buffer[i];
        }
        return result;
    }

    private boolean matches(Event event, int filterCode, long now) {
        switch (filterCode) {
            case 1:
                return event.getStatus(now) == TaskStatus.UPCOMING;
            case 2:
                return event.getStatus(now) == TaskStatus.ACTIVE;
            case 3:
                return event.getStatus(now) == TaskStatus.FINISHED;
            case 4:
                return event.isRepeating();
            case 5:
                return Event.toDateTime(event.getStartEvent())
                        .toLocalDate().equals(LocalDateTime.now().toLocalDate());
            default:
                return true;
        }
    }

    private Event[] toArray() {
        Event[] array = new Event[size];
        Node current = head;
        int i = 0;
        while (current != null) {
            array[i++] = current.event;
            current = current.next;
        }
        return array;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized boolean isEmpty() {
        return size == 0;
    }
}