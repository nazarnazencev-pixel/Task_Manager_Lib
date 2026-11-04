package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

public class TaskManager {

    private Event head;
    private Event tail;
    private int size;

    public TaskManager() {
        head = null;
        tail = null;
        size = 0;
    }

    public void add(Event event) {

        if (contains(event.getId())) {
            return;
        }

        if (head == null) {
            head = event;
            tail = event;
        } else {
            tail.setNext(event);
            event.setPrev(tail);
            tail = event;
        }

        size++;
    }

    public void remove(int id) {

        Event current = find(id);

        if (current == null) {
            return;
        }
        if (current.getPrev() != null) {
            current.getPrev().setNext(current.getNext());
        } else {
            head = current.getNext();
        }
        if (current.getNext() != null) {
            current.getNext().setPrev(current.getPrev());
        } else {
            tail = current.getPrev();
        }
        current.setNext(null);
        current.setPrev(null);
        size--;
    }

    public Event find(int id) {

        Event current = head;
        while (current != null) {
            if (current.getId() == id) {
                return current;
            }
            current = current.getNext();
        }
        return null;
    }

    public boolean contains(int id) {
        return find(id) != null;
    }

    public void checkEvents(long currentTime) {
        Event current = head;

        while (current != null) {
            if (!current.isNotified()
                    && currentTime >= current.getStartEvent()) {
                System.out.println("Напоминание: " + current.getDescription());
                current.setNotified(true);
            }
            current = current.getNext();
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}