package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

public enum TaskStatus {
    UPCOMING("предстоит"),
    ACTIVE("идёт сейчас"),
    FINISHED("завершено");

    private final String title;

    TaskStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}