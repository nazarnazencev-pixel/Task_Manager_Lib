package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;

public class Occurrence implements Comparable<Occurrence>{

    private final Event event;
    private final LocalDateTime start;
    private final LocalDateTime end;

    public Occurrence(Event event, LocalDateTime start, LocalDateTime end) {
        this.event = event;
        this.start = start;
        this.end = end;
    }

    public Event getEvent() {
        return event;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    @Override
    public String toString() {
        return event.getDescription() + " | "
                + start.format(Event.FORMATTER) + " - " + end.format(Event.FORMATTER);
    }

    @Override
    public int compareTo(Occurrence other) {
        int result = start.compareTo(other.start);
        if (result != 0) {
            return result;
        }
        return Integer.compare(event.getId(), other.event.getId());
    }
}