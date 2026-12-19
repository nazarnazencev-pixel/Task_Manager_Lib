package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Repet {

    private final int step;

    protected Repet(int step) {
        if (step < 1) {
            throw new IllegalArgumentException("Шаг повторения должен быть положительным");
        }
        this.step = step;
    }

    public int getStep() {
        return step;
    }

    protected abstract LocalDateTime shift(LocalDateTime base, long units);

    protected abstract long unitsBetween(LocalDateTime from, LocalDateTime to);

    public List<LocalDateTime> getStarts(LocalDateTime firstStart, LocalDateTime firstEnd, LocalDateTime from, LocalDateTime to) {Duration duration = Duration.between(firstStart, firstEnd);
        LocalDateTime earliest = from.minus(duration);
        long index = Math.max(0, unitsBetween(firstStart, earliest) / step - 1);

        List<LocalDateTime> result = new ArrayList<>();
        while (true) {
            LocalDateTime start = shift(firstStart, index * step);
            if (!start.isBefore(to)) {
                break;
            }
            if (start.plus(duration).isAfter(from)) {
                result.add(start);
            }
            index++;
        }
        return result;
    }
}