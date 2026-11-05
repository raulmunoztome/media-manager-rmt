package cat.institutmarianao.mediamanager.persistence.xml;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import cat.institutmarianao.mediamanager.model.Episode;
import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.model.Movie;
import cat.institutmarianao.mediamanager.model.Season;
import cat.institutmarianao.mediamanager.model.Series;
import cat.institutmarianao.mediamanager.persistence.ExerciseNotImplementedException;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Student exercise for importing catalog_jaxb.xml using JAXB with student-created binding classes.
 * File access must use traditional Java I/O. This class does not manage a Catalog.
 */
public class JaxbCatalogImporter {

    // ------------------------------------------------------------------
    // Clases de binding (espejo del XML). Fuera del modelo.
    // ------------------------------------------------------------------

    @XmlRootElement(name = "supplierCatalog")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "entries" })
    public static class CatalogXml {
        @XmlElementWrapper(name = "entries")
        @XmlElement(name = "entry")
        private List<EntryXml> entries = new ArrayList<>();

        public CatalogXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "sourceCode", "category", "generalInfo", "details" })
    public static class EntryXml {
        @XmlElement
        private int sourceCode;
        @XmlElement
        private String category;
        @XmlElement
        private GeneralInfoXml generalInfo;
        @XmlElement
        private DetailsXml details;

        public EntryXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "name", "director", "genre", "releaseDate", "service" })
    public static class GeneralInfoXml {
        @XmlElement
        private String name;
        @XmlElement
        private String director;
        @XmlElement
        private String genre;
        @XmlElement
        private String releaseDate;
        @XmlElement
        private String service;

        public GeneralInfoXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "movie", "show" })
    public static class DetailsXml {
        @XmlElement
        private MovieXml movie;
        @XmlElement
        private ShowXml show;

        public DetailsXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "minutes" })
    public static class MovieXml {
        @XmlElement
        private int minutes;

        public MovieXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "seasons" })
    public static class ShowXml {
        @XmlElementWrapper(name = "seasonBlocks")
        @XmlElement(name = "block")
        private List<SeasonXml> seasons = new ArrayList<>();

        public ShowXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "episodes" })
    public static class SeasonXml {
        @XmlAttribute(name = "number")
        private int number;
        @XmlElementWrapper(name = "episodeList")
        @XmlElement(name = "episode")
        private List<EpisodeXml> episodes = new ArrayList<>();

        public SeasonXml() {
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = { "order", "name", "minutes" })
    public static class EpisodeXml {
        @XmlElement
        private int order;
        @XmlElement
        private String name;
        @XmlElement
        private int minutes;

        public EpisodeXml() {
        }
    }

    // ------------------------------------------------------------------

    /**
     * Creates a stateless importer without opening any files.
     */
    public JaxbCatalogImporter() {
    }

    /**
     * Imports the source using JAXB with student-created binding classes, as required by Task 1.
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

        CatalogXml catalog;
        try (InputStream is = new BufferedInputStream(new FileInputStream(input))) {
            JAXBContext context = JAXBContext.newInstance(CatalogXml.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            // Por defecto JAXB ignora muchos errores de datos; así se aborta ante cualquiera
            unmarshaller.setEventHandler(event -> false);
            catalog = (CatalogXml) unmarshaller.unmarshal(is);
        } catch (JAXBException e) {
            throw new IOException("Error leyendo el XML: " + input.getPath(), e);
        }

        List<MediaContent> result = new ArrayList<>();
        for (EntryXml entry : catalog.entries) {
            try {
                result.add(convert(entry));
            } catch (RuntimeException e) {
                throw new IOException("Entrada inválida (sourceCode " + entry.sourceCode + ") en "
                        + input.getPath() + ": " + e.getMessage(), e);
            }
        }
        return result;
    }

    /** Convierte una entrada del XML en una Movie o una Series del modelo. */
    private MediaContent convert(EntryXml entry) {
        GeneralInfoXml info = Objects.requireNonNull(entry.generalInfo, "generalInfo");
        DetailsXml details = Objects.requireNonNull(entry.details, "details");
        LocalDate date = LocalDate.parse(info.releaseDate);

        if ("movie".equals(entry.category)) {
            MovieXml movie = Objects.requireNonNull(details.movie, "movie");
            return new Movie(info.name, info.director, info.genre, date, info.service, movie.minutes);
        }
        if ("show".equals(entry.category)) {
            ShowXml show = Objects.requireNonNull(details.show, "show");
            Series series = new Series(info.name, info.director, info.genre, date, info.service);
            for (SeasonXml seasonXml : show.seasons) {
                Season season = new Season(seasonXml.number);
                for (EpisodeXml ep : seasonXml.episodes) {
                    season.addEpisode(new Episode(ep.order, ep.name, ep.minutes));
                }
                series.addSeason(season);
            }
            return series;
        }
        throw new IllegalArgumentException("category desconocida: " + entry.category);
    }
}