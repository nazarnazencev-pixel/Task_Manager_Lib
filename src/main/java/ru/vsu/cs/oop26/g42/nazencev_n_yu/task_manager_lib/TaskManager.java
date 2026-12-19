package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;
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

    public int size() {
        return events.size();
    }
}