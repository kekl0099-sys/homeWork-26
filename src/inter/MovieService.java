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

    List<Movie> searchByActor(String actorName);

    List<Movie> searchByDirector(String directorName);

    List<Movie> searchByYear(int year);

    List<Actor> getActors();

    Map<String, String> getActorRoles(String actorName);
}
