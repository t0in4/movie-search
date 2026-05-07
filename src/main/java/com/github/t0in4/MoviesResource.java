package com.github.t0in4;

import io.quarkus.narayana.jta.runtime.TransactionConfiguration;
import io.quarkus.runtime.Startup;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

import java.util.List;
import java.util.Random;

@Path("/movies/api")
public class MoviesResource {
    @Inject
    MoviesParser moviesParser;

    @Inject
    EmbeddingCalculator embeddingCalculator;

    List<String> highRatings = List.of("Clint Eastwood",
            "Steven Spielberg", "Christopher Nolan", "Hayao Miyazaki");

    Random random = new Random();

    // without String poster
    public record MovieApiDto(String name, String plot, String director, double rating) {}

    @Startup
    @Transactional
    @TransactionConfiguration(timeout = 500)
    public void startup() {
        final List<MovieDto> movieDtos = moviesParser
                .loadMoviesGreaterThanReleaseDate(2007);
        movieDtos.stream()
                .map(m -> {
                    float[] vector = embeddingCalculator.calculateVector(m);
                    return new Movie(m.title(), m.director(), m.plot(), calculateRating(m), vector);
                })
                .forEach(movie -> {
                    movie.persist();
                });
    }

    private double calculateRating(MovieDto movieDto) {
        double rating = 0;
        if (highRatings.contains(movieDto.director())) {
            rating = random.nextDouble(4,5);
        }
        else {
            rating = random.nextDouble(0, 5);
        }
        return  Math.round(rating * 10) / 10.0;
    }

    @GET
    @Path("/search")
    public List<MovieApiDto> recommendMovies(
            @QueryParam("q") String description
    ) {
        float[] plotVector = embeddingCalculator
                .calculateVector(description);
        List<Movie> movies = Movie
                .suggestProducts(plotVector, highRatings);
        return movies.stream()
                .map(m -> new MovieApiDto(m.title, cutPlot(m.plot), m.director, m.rating))
                .toList();
    }
    private String cutPlot(String plot) {
        return plot.substring(0, Math.min(plot.length(), 400));
    }
}
