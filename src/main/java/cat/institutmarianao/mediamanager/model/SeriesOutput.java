package cat.institutmarianao.mediamanager.model;

import java.util.Comparator;
import java.util.List;

/**
 * Output binding class for one series in unified_catalog.json.
 */
public class SeriesOutput {
    private final int code;
    private final String title;
    private final String director;
    private final String genre;
    private final String releaseDate;
    private final String platform;
    private final long totalRuntime;
    private final List<SeasonOutput> seasons;

    public SeriesOutput(Series series) {
        this.code = series.getCode();
        this.title = series.getTitle();
        this.director = series.getDirector();
        this.genre = series.getGenre();
        this.releaseDate = series.getReleaseDate().toString();
        this.platform = series.getPlatform();
        this.totalRuntime = series.getTotalRuntime();
        this.seasons = series.getSeasons().stream()
                .sorted(Comparator.comparingInt(Season::getNumber))
                .map(SeasonOutput::new)
                .toList();
    }

    public int getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getDirector() {
        return director;
    }

    public String getGenre() {
        return genre;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public String getPlatform() {
        return platform;
    }

    public long getTotalRuntime() {
        return totalRuntime;
    }

    public List<SeasonOutput> getSeasons() {
        return seasons;
    }
}
