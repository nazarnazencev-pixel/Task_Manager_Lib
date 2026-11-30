package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Event {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final int id;

    private long startEvent;
    private long endEvent;

    private String description;

    /**
     * Для обычного события:
     * true означает, что напоминание уже было показано один раз.
     *
     * Для повторяющегося события:
     * true означает, что напоминание текущего окна уже было показано.
     */
    private boolean notified;

    private RepeatMode repeatMode;

    public Event(int id, long startEvent, long endEvent, String description) {
        this(id, startEvent, endEvent, description, RepeatMode.NONE);
    }

    public Event(
            int id,
            long startEvent,
            long endEvent,
            String description,
            RepeatMode repeatMode
    ) {
        validateTimes(startEvent, endEvent);
        validateDescription(description);

        this.id = id;
        this.startEvent = startEvent;
        this.endEvent = endEvent;
        this.description = description.trim();
        this.notified = false;
        this.repeatMode = repeatMode == null ? RepeatMode.NONE : repeatMode;
    }

    private static void validateTimes(long startEvent, long endEvent) {
        if (endEvent < startEvent) {
            throw new IllegalArgumentException(
                    "Время окончания не может быть раньше времени начала"
            );
        }
    }

    private static void validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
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

    public void setTimes(long startEvent, long endEvent) {
        validateTimes(startEvent, endEvent);

        this.startEvent = startEvent;
        this.endEvent = endEvent;

        /*
         * Если время изменили вручную, разрешаем новое уведомление
         * для нового временного окна.
         */
        this.notified = false;
    }

    public void setDescription(String description) {
        validateDescription(description);
        this.description = description.trim();
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public void setRepeatMode(RepeatMode repeatMode) {
        this.repeatMode = repeatMode == null ? RepeatMode.NONE : repeatMode;
    }

    public TaskStatus getStatus(long currentTime) {
        if (currentTime < startEvent) {
            return TaskStatus.UPCOMING;
        }

        if (currentTime <= endEvent) {
            return TaskStatus.ACTIVE;
        }

        return TaskStatus.FINISHED;
    }

    public boolean isRepeating() {
        return repeatMode != RepeatMode.NONE;
    }

    public static String formatTime(long millis) {
        return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(millis),
                ZoneId.systemDefault()
        ).format(FORMATTER);
    }

    @Override
    public String toString() {
        String repeatText = repeatMode == RepeatMode.NONE
                ? ""
                : " | повтор: " + repeatMode.getTitle();

        return String.format(
                "[%d] %s | %s — %s%s",
                id,
                description,
                formatTime(startEvent),
                formatTime(endEvent),
                repeatText
        );
    }
}