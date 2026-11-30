package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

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

    public TaskManager() {
        head = null;
        tail = null;
        size = 0;
    }

    public void add(Event event) {

        if (event == null) {
            throw new IllegalArgumentException("Событие не может быть null");
        }
        if (contains(event.getId())) {
            return;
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
    }

    public void remove(int id) {

        Node current = findNode(id);

        if (current == null) {
            return;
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
    }

    public Event find(int id) {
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

    public boolean contains(int id) {
        return findNode(id) != null;
    }

    public void checkEvents(long currentTime) {
        Node current = head;

        while (current != null) {
            Event event = current.event;
            if (!event.isNotified() && currentTime >= event.getStartEvent()) {
                System.out.println("Напоминание: " + event.getDescription());
                event.setNotified(true);
            }
            current = current.next;
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}