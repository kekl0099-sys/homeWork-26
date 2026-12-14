

import inter.MovieService;
import inter.MovieServiceImpl;
import model.Movie;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        MovieService movieService = new MovieServiceImpl();
        movieService.loadMovies("src/date/movies.json");

        while (true) {
            print("Коллекция");
            print("1.Показать фильм");
            print("2.Поиск по названию");
            print("3.Сортировать по году");
            print("4.Сортировать по названию");
            print("5.Сортировать по режисеру");
            print("0.Выход");
            print("Выберите: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    printMovies(movieService.getAllMovies());
                    break;
                case 2:
                    print("Ведите назвагие фильма");
                    String name = sc.nextLine();

                    List<Movie> found = movieService.searchByName(name);

                    if (found.isEmpty()) {
                        print("Не найдено");
                    }else {
                        printMovies(found);
                    }
                    break;
                case 3:
                    printSortedMovies(movieService.sortByYear(true), movieService.sortByYear(false), sc);
                    break;
                case 4:
                    printSortedMovies(movieService.sortByName(true), movieService.sortByName(false), sc);
                    break;
                case 5:
                    printSortedMovies(movieService.sortByDirector(true), movieService.sortByDirector(false), sc);
                    break;
                case 0:
                    sc.close();
                    return;
                default:
                    print("Неверный выбор");

            }
        }
    }

    private static void printSortedMovies(List<Movie> ascending,  List<Movie> descending, Scanner sc) {
        System.out.println("1. По возрастанию");
        System.out.println("2. По убыванию");
        System.out.print("Выберите порядок: ");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            printMovies(ascending);
        } else if (choice == 2) {
            printMovies(descending);
        } else {
            System.out.println("Неверный выбор!");
        }
    }

    private static void printMovies(List<Movie> movies) {

        if (movies.isEmpty()) {
            System.out.println("Коллекция пуста.");
            return;
        }

        for (Movie movie : movies) {
            System.out.println("\n----------------------------------");

            System.out.println("Название: " + movie.getName());
            System.out.println("Год: " + movie.getYear());
            System.out.println("Описание: " + movie.getDescription());
            System.out.println("Режиссер: " + movie.getDirector().getFullName());
            System.out.println("Актеры:");

            movie.getCast().forEach(actor -> System.out.println("  " + actor.getFullName() + " — " + actor.getRole())
            );
        }
        System.out.println("\nВсего фильмов: " + movies.size());
    }
    
    public static void print(String smg){
        System.out.println(smg);
    }
}
