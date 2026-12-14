package inter;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.Actor;
import model.Movie;
import model.MovieCollection;
import java.io.File;
import java.util.*;

public class MovieServiceImpl implements MovieService {

    private List<Movie> movies = new ArrayList<>();

    private Map<String, List<Movie>> actorMovies = new HashMap<>();
    private Map<String, List<Movie>> directorMovies = new HashMap<>();
    private Map<Integer, List<Movie>> yearMovies = new HashMap<>();


    @Override
    public void loadMovies(String path) {
        try {
            File file = new File(path);

            if (!file.exists()) {
                System.out.println("Файл не найден: " + file.getAbsolutePath());
                return;
            }

            ObjectMapper mapper = new ObjectMapper();

            MovieCollection collection = mapper.readValue(
                    new File(path),
                    MovieCollection.class
            );

            if (collection == null || collection.getMovies() == null) {
                System.out.println("В JSON нет списка фильмов");
                return;
            }

            movies = collection.getMovies();
            buildMaps();
            System.out.println("Фильмы успешно загружены");

        } catch (Exception e) {
            System.out.println("Ошибка загрузки JSON: " + e.getMessage());
        }
    }

    public void buildMaps() {
        actorMovies.clear();
        directorMovies.clear();
        yearMovies.clear();

        for (Movie movie : movies) {
            if (movie.getCast() != null) {
                for (Actor actor : movie.getCast()) {
                    actorMovies.computeIfAbsent(actor.getFullName(),  k -> new ArrayList<>()).add(movie);
                }
            }

            if (movie.getDirector() != null && movie.getDirector().getFullName() != null) {
                String direct = movie.getDirector().getFullName();
                directorMovies.computeIfAbsent(direct, k -> new ArrayList<>()).add(movie);
            }

            yearMovies.computeIfAbsent(movie.getYear(), k -> new ArrayList<>()).add(movie);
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
            if (movie.getName() != null && movie.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(movie);
            }
        }

        return result;
    }

    @Override
    public List<Movie> sortByYear(boolean ascending) {
        List<Movie> result = new ArrayList<>(movies);
        Comparator<Movie> comparator = Comparator.comparingInt(Movie::getYear);

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }

    @Override
    public List<Movie> sortByName(boolean ascending) {
        List<Movie> result = new ArrayList<>(movies);
        Comparator<Movie> comparator = Comparator.comparing(Movie::getName, String.CASE_INSENSITIVE_ORDER);

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }

    @Override
    public List<Movie> sortByDirector(boolean ascending) {
        List<Movie> result = new ArrayList<>(movies);
        Comparator<Movie> comparator = Comparator.comparing(movie -> movie.getDirector().getFullName(), String.CASE_INSENSITIVE_ORDER);

        if (!ascending) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }

    @Override
    public List<Movie> searchByActor(String actor) {
        Set<Movie> result = new LinkedHashSet<>();

        for(Map.Entry<String, List<Movie>> entry : actorMovies.entrySet()) {
            if (entry.getKey() != null && entry.getKey().toLowerCase().contains(actor.toLowerCase())) {
                result.addAll(entry.getValue());
            }
        }
        return new ArrayList<>(result);

    }

    @Override
    public List<Movie> searchByYear(int year) {
        return new ArrayList<>(yearMovies.getOrDefault(year, Collections.emptyList()));
    }

    @Override
    public List<Movie> searchByDirector(String directorName) {
        Set<Movie> result = new LinkedHashSet<>();

        for (Map.Entry<String, List<Movie>> entry : directorMovies.entrySet()) {
            if (entry.getKey().toLowerCase().contains(directorName.toLowerCase())) {
                result.addAll(entry.getValue());
            }
        }
        return new ArrayList<>(result);
    }

    @Override
    public Map<String, String> getActorRoles(String actorName) {
        Map<String, String> result = new LinkedHashMap<>();

        for (Movie movie : searchByActor(actorName)) {
            if (movie.getCast() == null) {
                continue;
            }

            for (Actor actor : movie.getCast()) {
                if (actor.getFullName() != null && actor.getFullName().toLowerCase().contains(actorName.toLowerCase())) {
                    result.put(movie.getName(), actor.getRole());
                }
            }
        }

        return result;
    }

    public List<Actor> getActors() {
        Map<String, Set<String>> uniqueActors = new HashMap<>();

        for (Movie movie : movies) {
            if (movie.getCast() == null) {
                continue;
            }

            for (Actor actor : movie.getCast()) {
                if (actor.getFullName() == null) {
                    continue;
                }

                uniqueActors.computeIfAbsent(actor.getFullName(), k -> new TreeSet<>()).add(actor.getRole());
            }
        }

        List<String> names = new ArrayList<>(uniqueActors.keySet());

        names.sort(String.CASE_INSENSITIVE_ORDER);

        List<Actor> result = new ArrayList<>();

        for (String name : names) {
            Actor actor = new Actor();

            actor.setFullName(name);
            actor.setRole(String.join(", ", uniqueActors.get(name)));

            result.add(actor);
        }
        return result;
    }

    @Override
    public List<Movie> sortMovies(List<Movie> source, int field, boolean ascending) {
        List<Movie> result = new ArrayList<>(source);

        Comparator<Movie> comparator;

        switch (field) {
            case 1:
                comparator = Comparator.comparingInt(Movie::getYear);
                break;
            case 2:
                comparator = Comparator.comparing(Movie::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case 3:
                comparator = Comparator.comparing(movie -> movie.getDirector().getFullName(), String.CASE_INSENSITIVE_ORDER);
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
}

