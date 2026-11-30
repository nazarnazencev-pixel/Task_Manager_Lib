package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final BufferedReader INPUT =
            new BufferedReader(new InputStreamReader(System.in));

    private static final TaskManager MANAGER = new TaskManager();

    public static void main(String[] args) {
        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor(runnable -> {
                    Thread thread = new Thread(runnable, "reminder-thread");
                    thread.setDaemon(true);
                    return thread;
                });

        /*
         * Фоновый поток только проверяет события и кладёт уведомления в очередь.
         * Он НЕ печатает в консоль.
         */
        scheduler.scheduleAtFixedRate(
                () -> MANAGER.checkEvents(System.currentTimeMillis()),
                0,
                1,
                TimeUnit.SECONDS
        );

        System.out.println("=== Консольный таск-менеджер ===");
        System.out.println("Формат даты: дд.мм.гггг чч:мм");
        System.out.println("Пример: 01.12.2026 15:30");

        try {
            runMenuLoop();
        } finally {
            scheduler.shutdownNow();
        }

        System.out.println("До встречи!");
    }

    private static void runMenuLoop() {
        boolean running = true;

        while (running) {
            printPendingNotifications();
            printMenu();

            String command = readLine("> ");

            if (command == null) {
                return;
            }

            /*
             * ВАЖНО:
             * Пользователь уже закончил ввод строки.
             * Теперь можно безопасно вывести накопившиеся уведомления.
             */
            printPendingNotifications();

            command = command.trim();

            try {
                switch (command) {
                    case "1" -> addEvent();
                    case "2" -> listWithFilter();
                    case "3" -> findEvent();
                    case "4" -> removeEvent();
                    case "5" -> editEvent();
                    case "0" -> running = false;
                    case "" -> {
                        // Просто Enter — ничего не делаем.
                    }
                    default -> System.out.println("Неизвестная команда");
                }
            } catch (IllegalArgumentException | DateTimeParseException exception) {
                System.out.println("Ошибка: " + exception.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("""
                
                Меню:
                1 — Добавить событие
                2 — Список событий с фильтром
                3 — Найти событие по id
                4 — Удалить событие по id
                5 — Редактировать событие
                0 — Выход
                """);
    }

    private static void printPendingNotifications() {
        List<String> notifications = MANAGER.drainNotifications();

        if (notifications.isEmpty()) {
            return;
        }

        System.out.println();
        System.out.println("========== УВЕДОМЛЕНИЯ ==========");

        for (String notification : notifications) {
            System.out.println(notification);
        }

        System.out.println("=================================");
        System.out.println();
    }

    private static void addEvent() {
        String description = readRequiredLine("Описание: ");

        long start = readTime("Начало Пример: 01.12.2026 15:30 ");
        long end = readTime("Конец Пример: 01.12.2026 16:30 ");

        RepeatMode repeatMode = readRepeatMode();

        Event event = MANAGER.create(start, end, description, repeatMode);

        System.out.println("Добавлено:");
        printEvent(event);
    }

    private static void listWithFilter() {
        if (MANAGER.isEmpty()) {
            System.out.println("Список пуст");
            return;
        }

        System.out.println("""
                
                Фильтр:
                0 — все
                1 — предстоящие
                2 — идут сейчас
                3 — завершённые
                4 — повторяющиеся
                5 — на сегодня
                """);

        String filter = readLine("> ").trim();
        long now = System.currentTimeMillis();

        List<Event> events = switch (filter) {
            case "1" -> MANAGER.filter(
                    event -> event.getStatus(now) == TaskStatus.UPCOMING
            );
            case "2" -> MANAGER.filter(
                    event -> event.getStatus(now) == TaskStatus.ACTIVE
            );
            case "3" -> MANAGER.filter(
                    event -> event.getStatus(now) == TaskStatus.FINISHED
            );
            case "4" -> MANAGER.filter(Event::isRepeating);
            case "5" -> MANAGER.filter(
                    event -> isToday(event.getStartEvent())
            );
            default -> MANAGER.getAllSorted();
        };

        if (events.isEmpty()) {
            System.out.println("Ничего не найдено");
            return;
        }

        System.out.println();
        System.out.println("Список событий:");

        for (Event event : events) {
            printEvent(event);
        }
    }

    private static void findEvent() {
        int id = readInt("id: ");

        Event event = MANAGER.find(id);

        if (event == null) {
            System.out.println("Событие не найдено");
            return;
        }

        printEvent(event);
    }

    private static void removeEvent() {
        int id = readInt("id: ");

        boolean removed = MANAGER.remove(id);

        if (removed) {
            System.out.println("Событие удалено");
        } else {
            System.out.println("Событие не найдено");
        }
    }

    private static void editEvent() {
        int id = readInt("id: ");

        Event event = MANAGER.find(id);

        if (event == null) {
            System.out.println("Событие не найдено");
            return;
        }

        System.out.println("Текущее событие:");
        printEvent(event);

        String description = readLine("Новое описание, Enter — оставить старое: ");

        if (!description.isBlank()) {
            event.setDescription(description);
        }

        String changeTime = readLine("Менять время? y/n: ");

        if (changeTime.equalsIgnoreCase("y")) {
            long start = readTime("Новое начало: ");
            long end = readTime("Новый конец: ");

            event.setTimes(start, end);
        }

        String changeRepeat = readLine("Менять повтор? y/n: ");

        if (changeRepeat.equalsIgnoreCase("y")) {
            RepeatMode repeatMode = readRepeatMode();
            event.setRepeatMode(repeatMode);
        }

        System.out.println("Обновлено:");
        printEvent(event);
    }

    private static RepeatMode readRepeatMode() {
        System.out.println("""
                
                Повтор:
                0 — без повтора
                1 — каждую минуту
                2 — каждый час
                3 — каждый день
                """);

        String choice = readLine("> ").trim();

        return switch (choice) {
            case "1" -> RepeatMode.MINUTELY;
            case "2" -> RepeatMode.HOURLY;
            case "3" -> RepeatMode.DAILY;
            default -> RepeatMode.NONE;
        };
    }

    private static void printEvent(Event event) {
        long now = System.currentTimeMillis();

        System.out.println(
                event + " | статус: " + event.getStatus(now).getTitle()
        );
    }

    private static long readTime(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();

            try {
                LocalDateTime dateTime = LocalDateTime.parse(text, FORMATTER);

                return dateTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();
            } catch (DateTimeParseException exception) {
                System.out.println(
                        "Некорректная дата. Пример: 01.12.2026 15:30"
                );
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();

            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException exception) {
                System.out.println("Нужно ввести целое число");
            }
        }
    }

    private static String readRequiredLine(String prompt) {
        while (true) {
            String text = readLine(prompt);

            if (!text.isBlank()) {
                return text;
            }

            System.out.println("Значение не может быть пустым");
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();

        try {
            String line = INPUT.readLine();

            if (line == null) {
                return "";
            }

            return line;
        } catch (IOException exception) {
            throw new RuntimeException("Ошибка чтения консоли", exception);
        }
    }

    private static boolean isToday(long millis) {
        LocalDate date = Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        return date.equals(LocalDate.now());
    }
}