package inter;

import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import inter.MovieService;
import model.Movie;
import model.MovieCollection;
import model.Actor;

import java.io.File;
import java.util.*;

public class MovieServiceImpl implements MovieService {

    private List<Movie> movies = new ArrayList<>();

    @Override
    public void loadMovies(String path) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            MovieCollection collection = mapper.readValue(
                    new File(path),
                    MovieCollection.class
            );

            movies = collection.getMovies();
            System.out.println("Фильмы успешно загружены!");

        } catch (Exception e) {
            System.out.println("Ошибка загрузки JSON: " + e.getMessage());
        }
    }


    @Override
    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies);
    }

    @Override
    public List<Movie> searchByName(String name) {
        List<Movie> result = new ArrayList<>();

        for (Movie movie : movies) {
            if (movie.getName().equalsIgnoreCase(name) || (movie.getName().toLowerCase().contains(name.toLowerCase()))) {
                result.add(movie);
            }
        }

        return result;
    }

    @Override
    public List<Movie> sortByYear(boolean ascending) {
        return List.of();
    }

    @Override
    public List<Movie> sortByName(boolean ascending) {
        return List.of();
    }

    @Override
    public List<Movie> sortByDirector(boolean ascending) {
        return List.of();
    }


    public List<Movie> searchByYear(boolean ascending) {
        List<Movie> result = new ArrayList<>(movies);

        Comparator<Movie> comparator = Comparator.comparingInt(Movie::getYear);

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }


    public List<Movie> searchByName(boolean ascending){
        List<Movie> result = new ArrayList<>(movies);

        Comparator<Movie> comparator = Comparator.comparing(Movie::getName, String.CASE_INSENSITIVE_ORDER);

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }


    public List<Movie> searchByDirector(boolean ascending){
        List<Movie> result = new ArrayList<>(movies);

        Comparator<Movie> comparator = Comparator.comparing(movie -> movie.getDirector().getFullName(), String.CASE_INSENSITIVE_ORDER);

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }

}