
package cat.institutmarianao.mediamanager.persistence.xml;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import cat.institutmarianao.mediamanager.model.Episode;
import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.model.Movie;
import cat.institutmarianao.mediamanager.model.Season;
import cat.institutmarianao.mediamanager.model.Series;

/**
 * Student exercise for generating unified_catalog.xml using DOM.
 * The class is independent of Main and must use traditional Java I/O.
 */
public class DomCatalogExporter {

    /**
     * Creates a stateless exporter without opening any files.
     */
    public DomCatalogExporter() {
    }

    /**
     * Replaces the requested file with the catalogue representation.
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

            if (content instanceof Movie) {
                movies.add((Movie) content);
            } else if (content instanceof Series) {
                series.add((Series) content);
            } else {
                throw new IllegalArgumentException("Unsupported media content type");
            }
        }

        Comparator<MediaContent> comparator =
                Comparator.comparing(MediaContent::getTitle,
                        String.CASE_INSENSITIVE_ORDER)
                        .thenComparingInt(MediaContent::getCode);

        movies.sort((a, b) -> comparator.compare(a, b));
        series.sort((a, b) -> comparator.compare(a, b));

        try {
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .newDocument();

            Element root = document.createElement("catalog");
            document.appendChild(root);

            Element moviesElement = document.createElement("movies");
            root.appendChild(moviesElement);

            for (Movie movie : movies) {
                Element movieElement = document.createElement("movie");
                moviesElement.appendChild(movieElement);

                appendText(document, movieElement, "code", movie.getCode());
                appendText(document, movieElement, "title", movie.getTitle());
                appendText(document, movieElement, "director", movie.getDirector());
                appendText(document, movieElement, "genre", movie.getGenre());
                appendText(document, movieElement, "releaseDate",
                        movie.getReleaseDate());
                appendText(document, movieElement, "platform", movie.getPlatform());
                appendText(document, movieElement, "runtime", movie.getRuntime());
            }

            Element seriesElement = document.createElement("series");
            root.appendChild(seriesElement);

            for (Series serie : series) {
                Element serieElement = document.createElement("serie");
                seriesElement.appendChild(serieElement);

                appendText(document, serieElement, "code", serie.getCode());
                appendText(document, serieElement, "title", serie.getTitle());
                appendText(document, serieElement, "director", serie.getDirector());
                appendText(document, serieElement, "genre", serie.getGenre());
                appendText(document, serieElement, "releaseDate",
                        serie.getReleaseDate());
                appendText(document, serieElement, "platform", serie.getPlatform());
                appendText(document, serieElement, "totalRuntime",
                        serie.getTotalRuntime());

                Element seasonsElement = document.createElement("seasons");
                serieElement.appendChild(seasonsElement);

                List<Season> seasons = new ArrayList<>(serie.getSeasons());
                seasons.sort(Comparator.comparingInt(Season::getNumber));

                for (Season season : seasons) {
                    Element seasonElement = document.createElement("season");
                    seasonsElement.appendChild(seasonElement);

                    appendText(document, seasonElement, "number",
                            season.getNumber());

                    Element episodesElement = document.createElement("episodes");
                    seasonElement.appendChild(episodesElement);

                    List<Episode> episodes =
                            new ArrayList<>(season.getEpisodes());
                    episodes.sort(Comparator.comparingInt(Episode::getNumber));

                    for (Episode episode : episodes) {
                        Element episodeElement =
                                document.createElement("episode");
                        episodesElement.appendChild(episodeElement);

                        appendText(document, episodeElement, "number",
                                episode.getNumber());
                        appendText(document, episodeElement, "title",
                                episode.getTitle());
                        appendText(document, episodeElement, "runtime",
                                episode.getRuntime());
                    }
                }
            }

            Transformer transformer =
                    TransformerFactory.newInstance().newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(
                    "{http://xml.apache.org/xslt}indent-amount", "2");

            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(output, false),
                    StandardCharsets.UTF_8)) {

                transformer.transform(
                        new DOMSource(document),
                        new StreamResult(writer));
            }

        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException(
                    "Could not generate catalogue XML: " + output.getAbsolutePath(),
                    e);
        } catch (IOException e) {
            throw new IOException(
                    "Could not write catalogue XML: " + output.getAbsolutePath(),
                    e);
        }
    }

    private void appendText(Document document, Element parent,
            String tagName, Object value) {

        Element element = document.createElement(tagName);
        element.setTextContent(String.valueOf(value));
        parent.appendChild(element);
    }
}
