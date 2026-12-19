package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class WeeklyRepet extends Repet {

    public WeeklyRepet() {
        this(1);
    }

    public WeeklyRepet(int step) {
        super(step);
    }

    @Override
    protected LocalDateTime shift(LocalDateTime base, long units) {
        return base.plusWeeks(units);
    }

    @Override
    protected long unitsBetween(LocalDateTime from, LocalDateTime to) {
        return ChronoUnit.WEEKS.between(from, to);
    }

}