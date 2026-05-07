package com.github.t0in4;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;

import static java.lang.Integer.parseInt;

@ApplicationScoped
public class MoviesParser {
    public List<MovieDto> loadMoviesGreaterThanReleaseDate(int releaseYear) {
        String location = "./protected/wiki_movie_plots_deduped.csv";
        try (Reader reader = new FileReader(location);
        CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())
        ) {
            List<MovieDto> movieDtos = csvParser
                    .stream()
                    .filter( r ->
                                    parseInt(r.get("Release Year")) > releaseYear)
                    .map(r -> new MovieDto(r.get("Title"),
                                    r.get("Director"),
                                    r.get("Plot"))
                            )
                    .toList();
            return movieDtos;
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
