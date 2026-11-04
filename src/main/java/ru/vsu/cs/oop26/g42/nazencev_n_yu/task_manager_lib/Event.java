package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

public class Event {

    private int id;
    private long startEvent;
    private long endEvent;
    private String description;

    private boolean notified;
    private Event next;
    private Event prev;

    public Event(int id, long startEvent, long endEvent, String description) {

        if (endEvent < startEvent) {
            System.out.println("Некорректное время события");
            return;
        }
        this.id = id;
        this.startEvent = startEvent;
        this.endEvent = endEvent;
        this.description = description;
        this.notified = false;
        this.next = null;
        this.prev = null;
    }

    public int getId() {
        return id;
    }

    public long getStartEvent() {
        return startEvent;
    }

    public long getEndEvent() {
        return endEvent;
    }

    public String getDescription() {
        return description;
    }

    public boolean isNotified() {
        return notified;
    }

    public Event getNext() {
        return next;
    }

    public Event getPrev() {
        return prev;
    }

    public void setStartEvent(long startEvent) {
        if (startEvent > endEvent) {
            System.out.println("Некорректное время начала события");
            return;
        }
        this.startEvent = startEvent;
    }

    public void setEndEvent(long endEvent) {
        if (endEvent < startEvent) {
            System.out.println("Время окончания не может быть раньше времени начала");
            return;
        }
        this.endEvent = endEvent;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    void setNext(Event next) {
        this.next = next;
    }

    void setPrev(Event prev) {
        this.prev = prev;
    }
}