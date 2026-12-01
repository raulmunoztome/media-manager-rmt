package cat.institutmarianao.mediamanager.model;

/**
 * Output binding class for one movie in unified_catalog.json.
 */
public class MovieOutput {
    private final int code;
    private final String title;
    private final String director;
    private final String genre;
    private final String releaseDate;
    private final String platform;
    private final int runtime;

    public MovieOutput(Movie movie) {
        this.code = movie.getCode();
        this.title = movie.getTitle();
        this.director = movie.getDirector();
        this.genre = movie.getGenre();
        this.releaseDate = movie.getReleaseDate().toString();
        this.platform = movie.getPlatform();
        this.runtime = movie.getRuntime();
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

    public int getRuntime() {
        return runtime;
    }
}
