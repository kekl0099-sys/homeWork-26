package menu;

import inter.MovieService;
import inter.MovieServiceImpl;
import model.Actor;
import model.Movie;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Menu {
    private final Scanner sc = new Scanner(System.in);
    private final MovieService movieService = new MovieServiceImpl();

    public void menu() {
        movieService.loadMovies("src/date/movies.json");

        while (true) {
            System.out.println("\n========== КОЛЛЕКЦИЯ ==========");
            System.out.println("1. Показать все фильмы");
            System.out.println("2. Поиск фильма по названию");
            System.out.println("3. Сортировка по году");
            System.out.println("4. Сортировка по названию");
            System.out.println("5. Сортировка по режиссёру");
            System.out.println("---------------------------------------");
            System.out.println("6. Поиск фильмов по актёру");
            System.out.println("7. Поиск фильмов по режиссёру");
            System.out.println("8. Поиск фильмов по году");
            System.out.println("9. Фильмы и роли актёра");
            System.out.println("10. Список всех актёров");
            System.out.println("---------------------------------------");
            System.out.println("11. Загрузить файл JSON");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    printMovies(movieService.getAllMovies());
                    break;
                case 2:
                    System.out.println("Введите название");
                    String name = sc.nextLine();

                    showSearchResult(movieService.searchByName(name));
                    break;
                case 3:
                    sortMainCollection(1);
                    break;
                case 4:
                    sortMainCollection(2);
                    break;
                case 5:
                    sortMainCollection(3);
                    break;
                case 6:
                    System.out.print("Введите имя актёра: ");
                    String actorName = sc.nextLine();

                    showSearchResult(movieService.searchByActor(actorName));
                    break;
                case 7:
                    System.out.print("Введите имя режиссёра: ");
                    String directorName = sc.nextLine();

                    showSearchResult(movieService.searchByDirector(directorName));
                    break;
                case 8:
                    System.out.print("Введите год фильма: ");
                    int year = readInt();

                    showSearchResult(movieService.searchByYear(year));
                    break;
                case 9:
                    System.out.print("Введите имя актёра: ");
                    String searchActor = sc.nextLine();

                    Map<String, String> roles = movieService.getActorRoles(searchActor);

                    if (roles.isEmpty()) {
                        System.out.println("Актёр не найден!");
                    } else {
                        System.out.println("\n========== ФИЛЬМЫ И РОЛИ ==========");

                        for (Map.Entry<String, String> entry : roles.entrySet()) {
                            System.out.println("Фильм: " + entry.getKey() + " | Роль: " + entry.getValue());
                        }
                    }
                    break;
                case 10:
                    printActors(movieService.getActors());
                    break;
                case 11:
                    System.out.print("Введите путь к JSON-файлу: ");
                    String path = sc.nextLine();

                    movieService.loadMovies(path);
                    break;
                case 0:
                    System.out.println("Программа завершена.");
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void printMovies(List<Movie> movies) {
        if (movies.isEmpty()) {
            System.out.println("Коллекция пуста.");
            return;
        }

        for (Movie movie : movies) {
            System.out.println("\n----------------------------------");
            System.out.println("Название: " + movie.getName());
            System.out.println("Год: " + movie.getYear());
            System.out.println("Описание: " + movie.getDescription());

            if (movie.getDirector() != null) {
                System.out.println("Режиссёр: " + movie.getDirector().getFullName());
            }

            System.out.println("Актёры:");

            if (movie.getCast() != null) {
                for (Actor actor : movie.getCast()) {
                    System.out.println("  " + actor.getFullName() + " — " + actor.getRole());
                }
            }

            System.out.println("\nВсего фильмов: " + movies.size());
        }
    }

    private void printActors(List<Actor> actors) {
        if (actors.isEmpty()) {
            System.out.println("Актёры не найдены.");
            return;
        }

        System.out.println("\n========== СПИСОК АКТЁРОВ ==========");

        for (Actor actor : actors) {
            System.out.println(actor.getFullName() + " — " + actor.getRole());
        }

        System.out.println("\nВсего актёров: " + actors.size());
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Введите корректное число: ");
            }
        }
    }

    private void sortMainCollection(int field) {
        System.out.println("\n1. По возрастанию");
        System.out.println("2. По убыванию");
        System.out.print("Выберите порядок: ");

        int order = readInt();

        if (order != 1 && order != 2) {
            System.out.println("Неверный выбор!");
            return;
        }

        List<Movie> result;

        if (field == 1) {
            result = movieService.sortByYear(order == 1);
        } else if (field == 2) {
            result = movieService.sortByName(order == 1);
        } else {
            result = movieService.sortByDirector(order == 1);
        }

        printMovies(result);
    }

    private void showSearchResult(List<Movie> result) {

        if (result.isEmpty()) {
            System.out.println("Ничего не найдено!");
            return;
        }

        printMovies(result);

        System.out.println("\nОтсортировать найденные фильмы?");
        System.out.println("1. Да");
        System.out.println("2. Нет");
        System.out.print("Выберите: ");

        int choice = readInt();

        if (choice == 1) {

            System.out.println("\n1. По году");
            System.out.println("2. По названию");
            System.out.println("3. По режиссёру");
            System.out.print("Выберите поле: ");

            int field = readInt();

            if (field < 1 || field > 3) {
                System.out.println("Неверный выбор!");
                return;
            }

            System.out.println("\n1. По возрастанию");
            System.out.println("2. По убыванию");
            System.out.print("Выберите порядок: ");

            int order = readInt();

            if (order != 1 && order != 2) {
                System.out.println("Неверный выбор!");
                return;
            }

            List<Movie> sorted = movieService.sortMovies(result, field, order == 1);

            System.out.println("\n========== ОТСОРТИРОВАННАЯ ВЫБОРКА ==========");

            printMovies(sorted);
        }
    }
}
