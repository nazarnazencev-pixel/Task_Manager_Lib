package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.*;
import java.time.format.*;
import java.util.List;

public class Event {

    private final int id;
    private LocalDateTime startEvent;
    private LocalDateTime endEvent;
    private String description;
    private Repet repet;
    private final Reminder reminder = new Reminder();
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");


    public Event(int id, LocalDateTime startEvent, LocalDateTime endEvent, String description) {
        if (endEvent.isBefore(startEvent)) {
            throw new IllegalArgumentException("Время окончания не может быть раньше времени начала");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
        this.id = id;
        this.startEvent = startEvent;
        this.endEvent = endEvent;
        this.description = description.trim();
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getStartEvent() {
        return startEvent;
    }
    public LocalDateTime getEndEvent() {
        return endEvent;
    }
    public String getDescription() {
        return new String(description);
    }

    public Reminder getReminder() {
        return reminder;
    }

    public Repet getRepetition() {
        return repet;
    }

    public boolean isRepeating() {
        return repet != null;
    }

    public void setTimes(LocalDateTime startEvent, LocalDateTime endEvent) {
        if (endEvent.isBefore(startEvent)) {
            throw new IllegalArgumentException("Время окончания не может быть раньше времени начала");
        }
        this.startEvent = startEvent;
        this.endEvent = endEvent;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
        this.description = description.trim();
    }

    public void setRepetition(Repet repet) {
        this.repet = repet;
    }

    public List<LocalDateTime> getStartsInRange(LocalDateTime from, LocalDateTime to) {
        if (repet != null) {
            return repet.getStarts(startEvent, endEvent, from, to);
        }
        if (startEvent.isBefore(to) && endEvent.isAfter(from)) {
            return List.of(startEvent);
        }
        return List.of();
    }

}