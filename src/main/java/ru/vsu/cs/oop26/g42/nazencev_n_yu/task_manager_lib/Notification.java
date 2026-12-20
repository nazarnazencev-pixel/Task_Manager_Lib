package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;


public class Notification  implements Comparable<Notification>{

    private final Event event;
    private final LocalDateTime eventStart;
    private final LocalDateTime remindAt;

    public Notification(Event event, LocalDateTime eventStart, LocalDateTime remindAt) {
        this.event = event;
        this.eventStart = eventStart;
        this.remindAt = remindAt;
    }

    public Event getEvent() {
        return event;
    }

    public LocalDateTime getEventStart() {
        return eventStart;
    }

    public LocalDateTime getRemindAt() {
        return remindAt;
    }

    @Override
    public String toString() {
        return remindAt.format(Event.FORMATTER) + ": " + event.getDescription() + " (начало " + eventStart.format(Event.FORMATTER) + ")";
    }
    @Override
    public int compareTo(Notification other) {
        int result = remindAt.compareTo(other.remindAt);
        if (result != 0) {
            return result;
        }
        return Integer.compare(event.getId(), other.event.getId());
    }
}