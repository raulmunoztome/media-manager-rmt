package cat.institutmarianao.mediamanager.persistence.json;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;

import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.model.Movie;
import cat.institutmarianao.mediamanager.model.MovieOutput;
import cat.institutmarianao.mediamanager.model.Series;
import cat.institutmarianao.mediamanager.model.SeriesOutput;

/**
 * Student exercise for generating unified_catalog.json using Jackson Data Binding with ObjectMapper.
 * The class is independent of Main and must use traditional Java I/O.
 */
public class JacksonCatalogExporter {
    /**
     * Creates a stateless exporter without opening any files.
     */
    public JacksonCatalogExporter() {
    }

    /**
     * Replaces the requested file with the catalogue representation for Task 5.
     * Use student-created output binding classes and the exact movies and series
     * arrays in Task 5, including empty arrays and no additional properties.
     * Do not concatenate JSON text or use JsonGenerator or Gson.
     *
     * <p>Sort movies and series separately by ascending, case-insensitive title,
     * then ascending internal code for ties. Seasons and episodes must appear in
     * ascending numerical order within their parent. Dates use yyyy-MM-dd and
     * runtimes are whole minutes without units.
     *
     * <p>Receive already-coded objects and preserve their values, relationships
     * and original collection orders. Write UTF-8 using traditional Java I/O,
     * close resources, and do not print to the console. Replace previous output
     * completely; do not append. The caller creates missing parent directories.
     *
     * @param output destination file; never null
     * @param contents non-null catalogue collection with non-null, coded objects
     * @throws NullPointerException if an argument or content is null after implementation
     * @throws IllegalArgumentException if contents contain unassigned codes
     * @throws IOException if output, configuration or serialization fails;
     *         preserve the cause and useful file context
     */
    public void exportCatalog(File output, Collection<? extends MediaContent> contents)
            throws IOException {
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(contents, "contents");

        List<Movie> movies = new ArrayList<>();
        List<Series> series = new ArrayList<>();
        for (MediaContent content : contents) {
            Objects.requireNonNull(content, "content");
            if (content.getCode() <= 0) {
                throw new IllegalArgumentException("Content has an unassigned code");
            }
            if (content instanceof Movie movie) {
                movies.add(movie);
            } else if (content instanceof Series serie) {
                series.add(serie);
            } else {
                throw new IllegalArgumentException("Unsupported media content type");
            }
        }

        Comparator<MediaContent> comparator = Comparator
                .comparing(MediaContent::getTitle, String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(MediaContent::getCode);
        movies.sort(comparator);
        series.sort(comparator);

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("movies", movies.stream().map(MovieOutput::new).toList());
        root.put("series", series.stream().map(SeriesOutput::new).toList());

        ObjectMapper mapper = new ObjectMapper();
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(output, false), StandardCharsets.UTF_8)) {
            mapper.writerWithDefaultPrettyPrinter().writeValue(writer, root);
        } catch (IOException e) {
            throw new IOException("Could not write catalogue JSON: "
                    + output.getAbsolutePath(), e);
        }
    }
}
