package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


public record ReminderInterval(long beforeTime, ChronoUnit typeOftime) {

    public ReminderInterval {
        if (typeOftime != ChronoUnit.MINUTES && typeOftime != ChronoUnit.HOURS
                && typeOftime != ChronoUnit.DAYS && typeOftime != ChronoUnit.WEEKS) {
            throw new IllegalArgumentException("Допустимые единицы: минуты, часы, дни, недели");
        }
        if (beforeTime <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
    }

    public LocalDateTime before(LocalDateTime eventStart) {
        return eventStart.minus(beforeTime, typeOftime);
    }

    public Duration toDuration() {
        return typeOftime.getDuration().multipliedBy(beforeTime);
    }
}