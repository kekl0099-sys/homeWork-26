package inter;

import model.Actor;
import model.Movie;

import java.util.List;
import java.util.Map;

public interface MovieService {
    void loadMovies(String path);

    List<Movie> getAllMovies();

    List<Movie> searchByName(String name);

    List<Movie> sortByYear(boolean ascending);

    List<Movie> sortByName(boolean ascending);

    List<Movie> sortByDirector(boolean ascending);
}
