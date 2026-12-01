package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final TaskManager MANAGER = new TaskManager();

    public static void main(String[] args) {
        Thread reminderThread = new Thread(Main::reminderLoop, "reminder-thread");
        reminderThread.setDaemon(true);
        reminderThread.start();

        System.out.println("Консольный таск-менеджер");
        System.out.println("Формат даты: дд.мм.гггг чч:мм, например 02.12.2026 15:30");

        menuLoop();

        System.out.println("До встречи!");
    }

    private static void reminderLoop() {
        while (true) {
            MANAGER.checkEvents(System.currentTimeMillis());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private static void menuLoop() {
        boolean running = true;
        while (running) {
            printNotifications();
            printMenu();

            String command = readLine("> ");
            // строка уже введена, можно печатать то, что накопилось
            printNotifications();

            try {
                switch (command.trim()) {
                    case "1":
                        addEvent();
                        break;
                    case "2":
                        listWithFilter();
                        break;
                    case "3":
                        findEvent();
                        break;
                    case "4":
                        removeEvent();
                        break;
                    case "5":
                        editEvent();
                        break;
                    case "0":
                        running = false;
                        break;
                    case "":
                        break;
                    default:
                        System.out.println("Неизвестная команда");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1 - Добавить событие");
        System.out.println("2 - Список событий с фильтром");
        System.out.println("3 - Найти по id");
        System.out.println("4 - Удалить по id");
        System.out.println("5 - Редактировать");
        System.out.println("0 - Выход");
    }

    private static void printNotifications() {
        String text = MANAGER.takeNotifications();
        if (text.isEmpty()) {
            return;
        }
        System.out.println();
        System.out.println("--- Уведомления ---");
        System.out.print(text);
        System.out.println("-------------------");
    }

    private static void addEvent() {
        String description = readRequired("Описание: ");
        long start = readTime("Начало например 02.12.2026 15:30 : ");
        long end = readTime("Конец например 02.12.2026 15:35: ");
        RepeatMode mode = readRepeatMode();

        Event event = MANAGER.create(start, end, description, mode);
        System.out.println("Добавлено:");
        printEvent(event);
    }

    private static void listWithFilter() {
        if (MANAGER.isEmpty()) {
            System.out.println("Список пуст");
            return;
        }

        System.out.println();
        System.out.println("0 - все");
        System.out.println("1 - предстоящие");
        System.out.println("2 - идут сейчас");
        System.out.println("3 - завершённые");
        System.out.println("4 - повторяющиеся");
        System.out.println("5 - на сегодня");

        int code = readIntInRange("Фильтр: ", 0, 5);
        Event[] events = MANAGER.filter(code, System.currentTimeMillis());

        if (events.length == 0) {
            System.out.println("Ничего не найдено");
            return;
        }
        for (int i = 0; i < events.length; i++) {
            printEvent(events[i]);
        }
    }

    private static void findEvent() {
        Event event = MANAGER.find(readInt("id: "));
        if (event == null) {
            System.out.println("Событие не найдено");
            return;
        }
        printEvent(event);
    }

    private static void removeEvent() {
        if (MANAGER.remove(readInt("id: "))) {
            System.out.println("Событие удалено");
        } else {
            System.out.println("Событие не найдено");
        }
    }

    private static void editEvent() {
        Event event = MANAGER.find(readInt("id: "));
        if (event == null) {
            System.out.println("Событие не найдено");
            return;
        }

        System.out.println("Текущее событие:");
        printEvent(event);

        String description = readLine("Новое описание, Enter - оставить: ");
        if (!description.trim().isEmpty()) {
            event.setDescription(description);
        }

        if (readYesNo("Менять время?")) {
            long start = readTime("Новое начало: ");
            long end = readTime("Новый конец: ");
            event.setTimes(start, end);
        }

        if (readYesNo("Менять повтор?")) {
            event.setRepeatMode(readRepeatMode());
        }

        System.out.println("Обновлено:");
        printEvent(event);
    }

    private static RepeatMode readRepeatMode() {
        System.out.println();
        System.out.println("0 - без повтора");
        System.out.println("1 - каждую минуту");
        System.out.println("2 - каждый час");
        System.out.println("3 - каждый день");

        int code = readIntInRange("Повтор: ", 0, 3);
        switch (code) {
            case 1:
                return RepeatMode.MINUTELY;
            case 2:
                return RepeatMode.HOURLY;
            case 3:
                return RepeatMode.DAILY;
            default:
                return RepeatMode.NONE;
        }
    }

    private static void printEvent(Event event) {
        TaskStatus status = event.getStatus(System.currentTimeMillis());
        System.out.println(event + " | статус: " + status.getTitle());
    }

    // читаем только через nextLine, иначе после nextInt остаётся перевод строки
    private static String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        if (!INPUT.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return INPUT.nextLine();
    }

    private static String readRequired(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.trim().isEmpty()) {
                return text;
            }
            System.out.println("Значение не может быть пустым");
        }
    }

    private static long readTime(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                return Event.toMillis(LocalDateTime.parse(text, Event.FORMATTER));
            } catch (DateTimeParseException e) {
                System.out.println("Некорректная дата. Пример: 02.12.2026 15:30");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести целое число");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Введите число от " + min + " до " + max);
        }
    }

    private static boolean readYesNo(String prompt) {
        String answer = readLine(prompt + " y/n: ").trim();
        return answer.equalsIgnoreCase("y");
    }
}