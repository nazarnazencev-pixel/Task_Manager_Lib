package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


public class DailyRepet extends Repet {

    public DailyRepet() {
        this(1);
    }

    public DailyRepet(int step) {
        super(step);
    }

    @Override
    protected LocalDateTime shift(LocalDateTime base, long units) {
        return base.plusDays(units);
    }

    @Override
    protected long unitsBetween(LocalDateTime from, LocalDateTime to) {
        return ChronoUnit.DAYS.between(from, to);
    }

}