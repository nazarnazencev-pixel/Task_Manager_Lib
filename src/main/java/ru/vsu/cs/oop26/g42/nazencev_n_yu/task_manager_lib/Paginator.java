package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.util.ArrayList;
import java.util.List;

public class Paginator<T> {

    private  final List<T> items;
    private int pageSize;

    public Paginator(List<T> items, int pageSize) {
        if (items == null) {
            throw new IllegalArgumentException("Список не может быть null");
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("Размер страницы должен быть положительным");
        }
        this.items = new ArrayList<>(items);
        this.pageSize = pageSize;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalItems() {
        return items.size();
    }

    public int getPageCount() {
        return (items.size() + pageSize - 1) / pageSize;
    }

    public void setPageSize(int pageSize) {
        if (pageSize < 1) {
            throw new IllegalArgumentException("Размер страницы должен быть положительным");
        }
        this.pageSize = pageSize;
    }

    public List<T> getPage(int page) {
        if (page < 0) {
            throw new IllegalArgumentException("Номер страницы не может быть отрицательным");
        }
        long from = (long) page * pageSize;
        if (from >= items.size()) {
            return new ArrayList<>();
        }
        int to = (int) Math.min(items.size(), from + pageSize);
        return new ArrayList<>(items.subList((int) from, to));
    }
}