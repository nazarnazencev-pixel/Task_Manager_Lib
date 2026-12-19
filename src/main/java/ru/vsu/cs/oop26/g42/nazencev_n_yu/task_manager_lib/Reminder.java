package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Reminder {

    private final List<ReminderInterval> intervals = new ArrayList<>();

    public boolean add(long beforeTime, ChronoUnit typeOftime) {
        ReminderInterval interval = new ReminderInterval(beforeTime, typeOftime);
        if (intervals.contains(interval)) {
            return false;
        }
        intervals.add(interval);
        return true;
    }

    public boolean addAt(LocalDateTime eventStart, LocalDateTime remindAt) {
        long minutes = Duration.between(remindAt, eventStart).toMinutes();
        if (minutes <= 0) {
            throw new IllegalArgumentException("Напоминание должно быть раньше начала события хотя бы на минуту");
        }
        return add(minutes, ChronoUnit.MINUTES);
    }

    public boolean remove(long beforeTime, ChronoUnit typeOftime) {
        return intervals.remove(new ReminderInterval(beforeTime, typeOftime));
    }

    public List<ReminderInterval> getIntervals() {
        return List.copyOf(intervals);
    }

    public boolean isEmpty() {
        return intervals.isEmpty();
    }

    public List<LocalDateTime> getTimes(LocalDateTime eventStart) {
        List<LocalDateTime> result = new ArrayList<>();
        for (ReminderInterval interval : intervals) {
            result.add(interval.before(eventStart));
        }
        Collections.sort(result);
        return result;
    }

    public List<LocalDateTime> getTimesInRange(LocalDateTime eventStart, LocalDateTime from, LocalDateTime to) {
        List<LocalDateTime> result = new ArrayList<>();
        for (LocalDateTime time : getTimes(eventStart)) {
            if (!time.isBefore(from) && time.isBefore(to)) {
                result.add(time);
            }
        }
        return result;
    }

    public Duration getMaxLead() {
        Duration max = Duration.ZERO;
        for (ReminderInterval interval : intervals) {
            if (interval.toDuration().compareTo(max) > 0) {
                max = interval.toDuration();
            }
        }
        return max;
    }
}