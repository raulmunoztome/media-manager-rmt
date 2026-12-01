package cat.institutmarianao.mediamanager.model;

import java.util.Comparator;
import java.util.List;

/**
 * Output binding class for one season in unified_catalog.json.
 */
public class SeasonOutput {
    private final int number;
    private final List<EpisodeOutput> episodes;

    public SeasonOutput(Season season) {
        this.number = season.getNumber();
        this.episodes = season.getEpisodes().stream()
                .sorted(Comparator.comparingInt(Episode::getNumber))
                .map(EpisodeOutput::new)
                .toList();
    }

    public int getNumber() {
        return number;
    }

    public List<EpisodeOutput> getEpisodes() {
        return episodes;
    }
}
