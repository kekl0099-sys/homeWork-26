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

    private final Map<String, List<Movie>> actorMovies = new HashMap<>();
    private final Map<String, List<Movie>> directorMovies = new HashMap<>();
    private final Map<Integer, List<Movie>> yearMovies = new HashMap<>();

    @Override
    public void loadMovies(String path) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            MovieCollection collection = mapper.readValue(
                    new File(path),
                    MovieCollection.class
            );

            movies = collection.getMovies();

            buildMaps();

            System.out.println("Фильмы успешно загружены!");

        } catch (Exception e) {
            System.out.println("Ошибка загрузки JSON: " + e.getMessage());
        } catch (com.fasterxml.jackson.core.exc.StreamReadException e) {
            throw new RuntimeException(e);
        } catch (DatabindException e) {
            throw new RuntimeException(e);
        }
    }

    private void buildMaps() {
        actorMovies.clear();
        directorMovies.clear();
        yearMovies.clear();

        for (Movie movie : movies) {

            String director = movie.getDirector()
                    .getFullName()
                    .toLowerCase();

            directorMovies
                    .computeIfAbsent(director, k -> new ArrayList<>())
                    .add(movie);

            yearMovies
                    .computeIfAbsent(movie.getYear(), k -> new ArrayList<>())
                    .add(movie);

            for (Actor actor : movie.getCast()) {

                String name = actor.getFullName().toLowerCase();

                actorMovies
                        .computeIfAbsent(name, k -> new ArrayList<>())
                        .add(movie);
            }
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
            if (movie.getName().toLowerCase()
                    .contains(name.toLowerCase())) {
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

    @Override
    public List<Movie> searchByActor(String name) {
        String search = name.toLowerCase();
        Set<Movie> result = new LinkedHashSet<>();

        for (Map.Entry<String, List<Movie>> entry : actorMovies.entrySet()) {
            if (entry.getKey().contains(search)) {
                result.addAll(entry.getValue());
            }
        }

        return new ArrayList<>(result);
    }

    @Override
    public List<Movie> searchByDirector(String name) {
        String search = name.toLowerCase();
        Set<Movie> result = new LinkedHashSet<>();

        for (Map.Entry<String, List<Movie>> entry : directorMovies.entrySet()) {
            if (entry.getKey().contains(search)) {
                result.addAll(entry.getValue());
            }
        }

        return new ArrayList<>(result);
    }

    @Override
    public List<Movie> searchByYear(int year) {
        return new ArrayList<>(
                yearMovies.getOrDefault(year, Collections.emptyList())
        );
    }

    @Override
    public List<Actor> getActors() {
        return List.of();
    }

    @Override
    public List<Movie> sortMovies(
            List<Movie> source,
            int field,
            boolean ascending
    ) {
        List<Movie> result = new ArrayList<>(source);

        Comparator<Movie> comparator;

        switch (field) {
            case 1:
                comparator = Comparator.comparingInt(Movie::getYear);
                break;

            case 2:
                comparator = Comparator.comparing(
                        Movie::getName,
                        String.CASE_INSENSITIVE_ORDER
                );
                break;

            case 3:
                comparator = Comparator.comparing(
                        movie -> movie.getDirector().getFullName(),
                        String.CASE_INSENSITIVE_ORDER
                );
                break;

            default:
                return result;
        }

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);

        return result;
    }

    @Override
    public List<Actor> getAllActors() {
        Map<String, Actor> uniqueActors = new TreeMap<>(
                String.CASE_INSENSITIVE_ORDER
        );

        for (Movie movie : movies) {
            for (Actor actor : movie.getCast()) {
                uniqueActors.putIfAbsent(actor.getFullName(), actor);
            }
        }

        return new ArrayList<>(uniqueActors.values());
    }

    @Override
    public Map<String, String> getActorRoles(String name) {
        Map<String, String> result = new TreeMap<>();

        String search = name.toLowerCase();

        for (Map.Entry<String, List<Movie>> entry : actorMovies.entrySet()) {

            if (entry.getKey().contains(search)) {

                for (Movie movie : entry.getValue()) {
                    for (Actor actor : movie.getCast()) {

                        if (actor.getFullName().toLowerCase().contains(search)) {
                            result.put(
                                    movie.getName(),
                                    actor.getRole().trim()
                            );
                        }
                    }
                }
            }
        }

        return result;
    }
}