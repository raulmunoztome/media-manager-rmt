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

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import cat.institutmarianao.mediamanager.model.Episode;
import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.model.Movie;
import cat.institutmarianao.mediamanager.model.Season;
import cat.institutmarianao.mediamanager.model.Series;
import cat.institutmarianao.mediamanager.persistence.ExerciseNotImplementedException;

/**
 * Student exercise for importing contents_gson.json using Gson fromJson() with student-created binding classes.
 * File access must use traditional Java I/O. This class does not manage a Catalog.
 */
public class GsonCatalogImporter {

    // ------------------------------------------------------------------
    // Clases de binding (espejo del JSON). Fuera del modelo.
    // Los nombres de los campos coinciden con las claves del JSON.
    // ------------------------------------------------------------------

    public static class CatalogJson {
        private String source;
        private List<ItemJson> items;

        public CatalogJson() {
        }
    }

    public static class ItemJson {
        private int ref;
        private String kind;
        private String name;
        private CreditsJson credits;
        private MetadataJson metadata;
        private ContentJson content;

        public ItemJson() {
        }
    }

    public static class CreditsJson {
        private String director;

        public CreditsJson() {
        }
    }

    public static class MetadataJson {
        private String genre;
        private String releaseDate;
        private String availableOn;

        public MetadataJson() {
        }
    }

    public static class ContentJson {
        private int minutes;                 // solo en "film"
        private List<SeasonJson> seasons;    // solo en "show"

        public ContentJson() {
        }
    }

    public static class SeasonJson {
        private int index;
        private List<EpisodeJson> episodes;

        public SeasonJson() {
        }
    }

    public static class EpisodeJson {
        private int index;
        private String name;
        private int runtime;

        public EpisodeJson() {
        }
    }

    // ------------------------------------------------------------------

    /**
     * Creates a stateless importer without opening any files.
     */
    public GsonCatalogImporter() {
    }

    /**
     * Imports the source using Gson fromJson() with student-created binding classes, as required by Task 2.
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

        CatalogJson catalog;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(input), StandardCharsets.UTF_8))) {
            catalog = new Gson().fromJson(reader, CatalogJson.class);
        } catch (JsonParseException e) {
            throw new IOException("Error leyendo el JSON: " + input.getPath(), e);
        }

        if (catalog == null || catalog.items == null) {
            throw new IOException("JSON vacío o sin la lista \"items\": " + input.getPath());
        }

        List<MediaContent> result = new ArrayList<>();
        for (ItemJson item : catalog.items) {
            try {
                result.add(convert(item));
            } catch (RuntimeException e) {
                throw new IOException("Elemento inválido (ref " + (item == null ? "?" : item.ref) + ") en "
                        + input.getPath() + ": " + e.getMessage(), e);
            }
        }
        return result;
    }

    /** Convierte un elemento del JSON en una Movie o una Series del modelo. */
    private MediaContent convert(ItemJson item) {
        Objects.requireNonNull(item, "item");
        CreditsJson credits = Objects.requireNonNull(item.credits, "credits");
        MetadataJson metadata = Objects.requireNonNull(item.metadata, "metadata");
        ContentJson content = Objects.requireNonNull(item.content, "content");
        LocalDate date = LocalDate.parse(metadata.releaseDate);

        if ("film".equals(item.kind)) {
            return new Movie(item.name, credits.director, metadata.genre, date, metadata.availableOn,
                    content.minutes);
        }
        if ("show".equals(item.kind)) {
            Series series = new Series(item.name, credits.director, metadata.genre, date,
                    metadata.availableOn);
            for (SeasonJson seasonJson : Objects.requireNonNull(content.seasons, "seasons")) {
                Season season = new Season(seasonJson.index);
                for (EpisodeJson ep : Objects.requireNonNull(seasonJson.episodes, "episodes")) {
                    season.addEpisode(new Episode(ep.index, ep.name, ep.runtime));
                }
                series.addSeason(season);
            }
            return series;
        }
        throw new IllegalArgumentException("kind desconocido: " + item.kind);
    }
}