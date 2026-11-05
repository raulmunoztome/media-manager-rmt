package cat.institutmarianao.mediamanager.persistence.json;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;

import cat.institutmarianao.mediamanager.model.Episode;
import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.model.Movie;
import cat.institutmarianao.mediamanager.model.Season;
import cat.institutmarianao.mediamanager.model.Series;
import cat.institutmarianao.mediamanager.persistence.ExerciseNotImplementedException;

/**
 * Student exercise for importing contents_jackson.json using Jackson ObjectMapper.readValue() with student-created binding classes.
 * File access must use traditional Java I/O. This class does not manage a Catalog.
 */
public class JacksonCatalogImporter {

    // ------------------------------------------------------------------
    // Clases de binding (espejo del JSON). Fuera del modelo.
    // Los nombres de los campos coinciden con las claves del JSON.
    // ------------------------------------------------------------------

    public static class CatalogJson {
        private String provider;
        private List<RecordJson> records;

        public CatalogJson() {
        }
    }

    public static class RecordJson {
        private String externalId;
        private String mediaType;
        private String title;
        private String director;
        private String genre;
        private String releaseDate;
        private String platform;
        private MovieDetailsJson movieDetails;     // solo en MOVIE
        private SeriesDetailsJson seriesDetails;   // solo en SERIES

        public RecordJson() {
        }
    }

    public static class MovieDetailsJson {
        private int durationMinutes;

        public MovieDetailsJson() {
        }
    }

    public static class SeriesDetailsJson {
        private List<SeasonJson> seasons;

        public SeriesDetailsJson() {
        }
    }

    public static class SeasonJson {
        private int seasonNumber;
        private List<ChapterJson> chapters;

        public SeasonJson() {
        }
    }

    public static class ChapterJson {
        private int chapterNumber;
        private String title;
        private int durationMinutes;

        public ChapterJson() {
        }
    }

    // ------------------------------------------------------------------

    /**
     * Creates a stateless importer without opening any files.
     */
    public JacksonCatalogImporter() {
    }

    /**
     * Imports the source using Jackson ObjectMapper.readValue() with student-created binding classes, as required by Task 2.
     *
     * <p>Return a non-null list of newly constructed domain objects in document
     * order, with internal codes left at zero. Preserve all required descriptive
     * information and any complete series, season and episode hierarchy.
     * A valid empty source produces an empty list. Malformed or invalid data
     * must be reported, not silently discarded.
     *
     * <p>Use traditional Java I/O, respect the source encoding (UTF-8 for the
     * supplied files), close opened resources and do not print to the console.
     * Do not depend on Catalog or assign internal codes. Binding classes, where
     * required, are part of the student exercise and must remain outside the model.
     *
     * @param input source file; never null
     * @return newly constructed, uncoded contents in source order; never null
     * @throws NullPointerException if input is null after implementation
     * @throws IOException if reading, parsing, binding, configuration or data
     *         validation fails; preserve the cause and useful file context
     * @throws ExerciseNotImplementedException while this exercise is unfinished
     */
    public List<MediaContent> importContents(File input) throws IOException {
        Objects.requireNonNull(input, "input");

        ObjectMapper mapper = new ObjectMapper();
        // Permite rellenar los campos privados sin getters ni setters
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);

        CatalogJson catalog;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(input), StandardCharsets.UTF_8))) {
            catalog = mapper.readValue(reader, CatalogJson.class);
        } catch (IOException e) {
            throw new IOException("Error leyendo el JSON: " + input.getPath(), e);
        }

        if (catalog == null || catalog.records == null) {
            throw new IOException("JSON vacío o sin la lista \"records\": " + input.getPath());
        }

        List<MediaContent> result = new ArrayList<>();
        for (RecordJson record : catalog.records) {
            try {
                result.add(convert(record));
            } catch (RuntimeException e) {
                throw new IOException("Registro inválido (externalId "
                        + (record == null ? "?" : record.externalId) + ") en " + input.getPath() + ": "
                        + e.getMessage(), e);
            }
        }
        return result;
    }

    /** Convierte un registro del JSON en una Movie o una Series del modelo. */
    private MediaContent convert(RecordJson rec) {
        Objects.requireNonNull(rec, "record");
        LocalDate date = LocalDate.parse(rec.releaseDate);

        if ("MOVIE".equals(rec.mediaType)) {
            MovieDetailsJson details = Objects.requireNonNull(rec.movieDetails, "movieDetails");
            return new Movie(rec.title, rec.director, rec.genre, date, rec.platform,
                    details.durationMinutes);
        }
        if ("SERIES".equals(rec.mediaType)) {
            SeriesDetailsJson details = Objects.requireNonNull(rec.seriesDetails, "seriesDetails");
            Series series = new Series(rec.title, rec.director, rec.genre, date, rec.platform);
            for (SeasonJson seasonJson : Objects.requireNonNull(details.seasons, "seasons")) {
                Season season = new Season(seasonJson.seasonNumber);
                for (ChapterJson ch : Objects.requireNonNull(seasonJson.chapters, "chapters")) {
                    season.addEpisode(new Episode(ch.chapterNumber, ch.title, ch.durationMinutes));
                }
                series.addSeason(season);
            }
            return series;
        }
        throw new IllegalArgumentException("mediaType desconocido: " + rec.mediaType);
    }
}