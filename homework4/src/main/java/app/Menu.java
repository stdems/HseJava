package app;

import model.Core;
import model.Failure;
import model.Launch;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private final LaunchService service;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(LaunchService service) {
        this.service = service;
    }

    public void run() {
        while (true) {
            printMenu();
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1 -> showAllLaunches();
                    case 2 -> showLatestLaunch();
                    case 3 -> searchByDate();
                    case 4 -> showSuccessful();
                    case 5 -> showFailed();
                    case 6 -> clearCache();
                    case 7 -> { System.out.println("Пока марат/кирилл"); return; }
                    default -> System.out.println("Неверный вариант, попробуйте ещё раз.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== SpaceX Launch Explorer ===");
        System.out.println("1. Показать все запуски");
        System.out.println("2. Показать последний запуск");
        System.out.println("3. Поиск по дате");
        System.out.println("4. Показать успешные запуски");
        System.out.println("5. Показать неудачные запуски");
        System.out.println("6. Очистить кеш");
        System.out.println("7. Выход");
        System.out.print("Выберите: ");
    }

    private void showAllLaunches() {
        List<Launch> launches = service.getAllLaunches();
        System.out.println("Найдено: " + launches.size() + " запусков");
        launches.forEach(this::printLaunchShort);
    }

    private void showLatestLaunch() {
        Launch l = service.getLatest();
        if (l == null) {
            System.out.println("Не удалось получить последний запуск");
            return;
        }
        printLaunchDetailed(l);
    }

    private void searchByDate() {
        System.out.print("Введите начальную дату (ГГГГ-ММ-ДД): ");
        String from = scanner.nextLine().trim();
        System.out.print("Введите конечную дату (ГГГГ-ММ-ДД): ");
        String to = scanner.nextLine().trim();
        List<Launch> results = service.queryByDate(from, to);
        System.out.println("Найдено: " + results.size() + " запусков");
        results.forEach(this::printLaunchShort);
    }

    private void showSuccessful() {
        List<Launch> launches = service.queryBySuccess(true);
        System.out.println("Найдено: " + launches.size() + " успешных запусков");
        launches.forEach(this::printLaunchShort);
    }

    private void showFailed() {
        List<Launch> launches = service.queryBySuccess(false);
        System.out.println("Найдено: " + launches.size() + " неудачных запусков");
        launches.forEach(this::printLaunchShort);
    }

    private void clearCache() {
        service.clearCache();
        System.out.println("Кеш очищен йо");
    }

    private void printLaunchShort(Launch l) {
        String date = l.getDateUtc() != null ? l.getDateUtc().substring(0, 10) : "неизвестно";
        String success = l.getSuccess() == null ? "неизвестно" : (l.getSuccess() ? "да" : "нет");
        System.out.printf("#%-3d %-30s | %s | Успех: %s%n",
                l.getFlightNumber(), l.getName(), date, success);
    }

    private void printLaunchDetailed(Launch l) {
        System.out.println("----------------------------------------");
        System.out.println("Запуск:      " + l.getName());
        System.out.println("Номер:       #" + l.getFlightNumber());
        System.out.println("Дата:        " + l.getDateUtc());
        System.out.println("Успех:       " + (l.getSuccess() == null ? "неизвестно" : (l.getSuccess() ? "да" : "нет")));
        System.out.println("Описание:    " + (l.getDetails() != null ? l.getDetails() : "Н/Д"));

        if (l.getFailures() != null && !l.getFailures().isEmpty()) {
            System.out.println("Неудачи:");
            for (Failure f : l.getFailures()) {
                System.out.println("  - Время: " + f.getTime() + "с | Причина: " + f.getReason());
            }
        }

        if (l.getCores() != null && !l.getCores().isEmpty()) {
            System.out.println("Ступени:");
            for (Core c : l.getCores()) {
                System.out.println("  - ID: " + c.getCore()
                        + " | Повторное использование: " + c.getReused()
                        + " | Посадка: " + c.getLandingSuccess());
            }
        }
        System.out.println("----------------------------------------");
    }
}
