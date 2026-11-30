package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

public enum RepeatMode {
    NONE("без повтора", 0L),
    MINUTELY("каждую минуту", 60_000L),
    HOURLY("каждый час", 3_600_000L),
    DAILY("каждый день", 86_400_000L);

    private final String title;
    private final long intervalMillis;

    RepeatMode(String title, long intervalMillis) {
        this.title = title;
        this.intervalMillis = intervalMillis;
    }

    public String getTitle() {
        return title;
    }

    public long getIntervalMillis() {
        return intervalMillis;
    }
}