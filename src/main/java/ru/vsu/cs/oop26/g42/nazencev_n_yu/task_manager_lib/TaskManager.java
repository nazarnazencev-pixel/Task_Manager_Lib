package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.*;
import java.util.*;

public class TaskManager {

    private final List<Event> events;
    private int nextId;
    public TaskManager() {
        this.events = new ArrayList<>();
        this.nextId = 1;
    }

    public Event create(LocalDateTime start, LocalDateTime end, String description) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Время начала и окончания обязательно");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Время окончания должно быть позже времени начала");
        }
        if (description == null || description.isEmpty()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
        Event event = new Event(nextId++, start, end, description);
        events.add(event);
        return event;
    }

    public boolean remove(Event event) {
        return events.remove(event);
    }

    public List<Event> getEventsInRange(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null || !to.isAfter(from)) {
            throw new IllegalArgumentException("Некорректный временной интервал");
        }
        List<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (!event.getStartEvent().isAfter(to) && !event.getEndEvent().isBefore(from)) {
                result.add(event);
            }
        }
        result.sort(Comparator.comparing(Event::getStartEvent));
        return result;
    }

    public List<Occurrence> getOccurrences(LocalDateTime from, LocalDateTime to) {
        checkRange(from, to);
        List<Occurrence> result = new ArrayList<>();

        for (Event event : events) {
            Duration duration = Duration.between(event.getStartEvent(), event.getEndEvent());
            for (LocalDateTime start : event.getStartsInRange(from, to)) {
                LocalDateTime end = start.plus(duration);
                result.add(new Occurrence(event, start, end));
            }
        }

        Collections.sort(result);
        return result;
    }

    public List<Notification> getReminders(LocalDateTime from, LocalDateTime to) {
        checkRange(from, to);
        List<Notification> result = new ArrayList<>();

        for (Event event : events) {
            Reminder reminder = event.getReminder();
            if (reminder.isEmpty()) {
                continue;
            }
            LocalDateTime searchTo = to.plus(reminder.getMaxLead());

            for (LocalDateTime start : event.getStartsInRange(from, searchTo)) {
                for (LocalDateTime time : reminder.getTimesInRange(start, from, to)) {
                    result.add(new Notification(event, start, time));
                }
            }
        }

        Collections.sort(result);
        return result;
    }

    public boolean isEmpty() {
        return events.isEmpty();
    }

    public int size() {
        return events.size();
    }

    private static void checkRange(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null || !to.isAfter(from)) {
            throw new IllegalArgumentException("Некорректный временной интервал");
        }
    }
}