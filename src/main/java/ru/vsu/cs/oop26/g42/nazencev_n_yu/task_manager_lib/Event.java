package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Event {
    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final int id;
    private long startEvent;
    private long endEvent;
    private String description;
    private boolean notified;
    private RepeatMode repeatMode;

    public Event(int id, long startEvent, long endEvent, String description) {
        this(id, startEvent, endEvent, description, RepeatMode.NONE);
    }

    public Event(int id, long startEvent, long endEvent,
                 String description, RepeatMode repeatMode) {
        if (endEvent < startEvent) {
            throw new IllegalArgumentException(
                    "Время окончания не может быть раньше времени начала");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
        this.id = id;
        this.startEvent = startEvent;
        this.endEvent = endEvent;
        this.description = description.trim();
        this.notified = false;
        this.repeatMode = repeatMode == null ? RepeatMode.NONE : repeatMode;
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

    public RepeatMode getRepeatMode() {
        return repeatMode;
    }

    public boolean isRepeating() {
        return repeatMode != RepeatMode.NONE;
    }

    // время меняем сразу с двух сторон, иначе start может стать больше end
    public void setTimes(long startEvent, long endEvent) {
        if (endEvent < startEvent) {
            throw new IllegalArgumentException(
                    "Время окончания не может быть раньше времени начала");
        }
        this.startEvent = startEvent;
        this.endEvent = endEvent;
        this.notified = false;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
        this.description = description.trim();
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public void setRepeatMode(RepeatMode repeatMode) {
        this.repeatMode = repeatMode == null ? RepeatMode.NONE : repeatMode;
    }

    public TaskStatus getStatus(long now) {
        if (now < startEvent) {
            return TaskStatus.UPCOMING;
        }
        if (now <= endEvent) {
            return TaskStatus.ACTIVE;
        }
        return TaskStatus.FINISHED;
    }

    public static long toMillis(LocalDateTime dateTime) {
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static LocalDateTime toDateTime(long millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
    }

    public static String formatTime(long millis) {
        return toDateTime(millis).format(FORMATTER);
    }

    @Override
    public String toString() {
        String repeat = repeatMode == RepeatMode.NONE
                ? ""
                : " | повтор: " + repeatMode.getTitle();
        return "[" + id + "] " + description
                + " | " + formatTime(startEvent)
                + " — " + formatTime(endEvent)
                + repeat;
    }
}