package cat.institutmarianao.mediamanager.model;

/**
 * Output binding class for one episode in unified_catalog.json.
 */
public class EpisodeOutput {
    private final int number;
    private final String title;
    private final int runtime;

    public EpisodeOutput(Episode episode) {
        this.number = episode.getNumber();
        this.title = episode.getTitle();
        this.runtime = episode.getRuntime();
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public int getRuntime() {
        return runtime;
    }
}
