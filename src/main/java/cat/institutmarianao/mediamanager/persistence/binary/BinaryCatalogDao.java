package cat.institutmarianao.mediamanager.persistence.binary;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.model.Series;

/**
 * Student exercise for binary catalogue creation and direct lookup.
 * All binary file access belongs here and must use RandomAccessFile.
 */
public class BinaryCatalogDao {
    /** Number of UTF-16 code units reserved for the title. */
    private static final int TITLE_LENGTH = 40;

    /** Size in bytes of one record: int + 40 chars + char + long + int + int. */
    private static final int RECORD_SIZE = 4 + TITLE_LENGTH * 2 + 2 + 8 + 4 + 4;

    /**
     * Creates a stateless DAO without opening or restoring a file.
     */
    public BinaryCatalogDao() {
    }

    /**
     * Replaces the binary file with the current in-memory catalogue using Task 6's layout.
     *
     * <p>Each record occupies exactly 102 bytes. Fields, in order, are code
     * (int), title (40 Java char values), type (char, P or S), release date
     * (long epoch day), season count (int) and total episode count (int).
     * Movie season and episode counts are zero.
     *
     * <p>Codes must be unique and contiguous starting at one. Physical placement
     * depends on code, independently of collection iteration order. Titles shorter
     * than 40 UTF-16 code units are padded with spaces; longer titles are rejected
     * with a meaningful exception and must never be silently truncated.
     * Contents from successful imports are sufficient; all source files need not
     * have been imported successfully.
     *
     * <p>Use RandomAccessFile and current domain objects without rereading sources.
     * Preserve all source objects and collections, close resources, replace any
     * previous contents completely, and do not print to the console.
     * The caller creates missing parent directories.
     *
     * @param output destination file; never null
     * @param contents current non-null catalogue collection without null elements
     * @throws NullPointerException if an argument or content is null after implementation
     * @throws IllegalArgumentException if codes violate the contract or a title
     *         exceeds 40 UTF-16 code units
     * @throws IOException if binary output fails; preserve cause and file context
     */
    public void createCatalog(File output, Collection<? extends MediaContent> contents)
            throws IOException {
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(contents, "contents");

        // Validate everything before touching the file, so an invalid catalogue
        // never destroys a previous valid file.
        MediaContent[] byCode = new MediaContent[contents.size()];
        for (MediaContent content : contents) {
            Objects.requireNonNull(content, "content");
            int code = content.getCode();
            if (code < 1 || code > byCode.length) {
                throw new IllegalArgumentException("Codes must be contiguous from 1 to "
                        + byCode.length + ", found code " + code);
            }
            if (byCode[code - 1] != null) {
                throw new IllegalArgumentException("Duplicate code: " + code);
            }
            if (content.getTitle().length() > TITLE_LENGTH) {
                throw new IllegalArgumentException("Title of code " + code + " exceeds "
                        + TITLE_LENGTH + " UTF-16 code units: " + content.getTitle());
            }
            byCode[code - 1] = content;
        }

        try (RandomAccessFile file = new RandomAccessFile(output, "rw")) {
            file.setLength(0);
            file.setLength((long) byCode.length * RECORD_SIZE);
            for (MediaContent content : byCode) {
                file.seek((long) (content.getCode() - 1) * RECORD_SIZE);
                writeRecord(file, content);
            }
        } catch (IOException e) {
            throw new IOException("Cannot create binary catalogue " + output + ": "
                    + e.getMessage(), e);
        }
    }

    private void writeRecord(RandomAccessFile file, MediaContent content) throws IOException {
        file.writeInt(content.getCode());

        String title = content.getTitle();
        for (int i = 0; i < TITLE_LENGTH; i++) {
            file.writeChar(i < title.length() ? title.charAt(i) : ' ');
        }

        file.writeChar(content.getType());
        file.writeLong(content.getReleaseDate().toEpochDay());

        int seasons = 0;
        int episodes = 0;
        if (content instanceof Series series) {
            seasons = series.getSeasonCount();
            episodes = series.getEpisodeCount();
        }
        file.writeInt(seasons);
        file.writeInt(episodes);
    }

    /**
     * Retrieves a summary by direct access using RandomAccessFile.
     *
     * <p>Return a BinaryCatalogRecord for an existing code, or an empty Optional
     * for an absent positive code in a valid file. Missing, unreadable or malformed
     * files are errors, not absent records. The returned title excludes physical
     * trailing padding spaces; its release date is a LocalDate.
     * Close resources and do not print to the console or alter the file.
     * This lookup must never restore or modify an in-memory Catalog.
     *
     * @param input binary catalogue file; never null
     * @param code positive internal code
     * @return the requested summary or empty when absent; never null
     * @throws NullPointerException if input is null after implementation
     * @throws IllegalArgumentException if code is not positive
     * @throws IOException if input is missing, unreadable, malformed or cannot be
     *         decoded; preserve the cause and useful file context
     */
    public Optional<BinaryCatalogRecord> findByCode(File input, int code) throws IOException {
        Objects.requireNonNull(input, "input");
        if (code <= 0) {
            throw new IllegalArgumentException("code must be positive: " + code);
        }

        try (RandomAccessFile file = new RandomAccessFile(input, "r")) {
            long length = file.length();
            if (length % RECORD_SIZE != 0) {
                throw new IOException("Malformed binary catalogue " + input + ": length "
                        + length + " is not a multiple of " + RECORD_SIZE);
            }
            if (code > length / RECORD_SIZE) {
                return Optional.empty();
            }

            file.seek((long) (code - 1) * RECORD_SIZE);
            return Optional.of(readRecord(file, input, code));
        } catch (IOException e) {
            throw new IOException("Cannot read binary catalogue " + input + ": "
                    + e.getMessage(), e);
        }
    }

    private BinaryCatalogRecord readRecord(RandomAccessFile file, File input, int code)
            throws IOException {
        int storedCode = file.readInt();
        if (storedCode != code) {
            throw new IOException("Malformed binary catalogue " + input + ": record "
                    + code + " contains code " + storedCode);
        }

        char[] titleChars = new char[TITLE_LENGTH];
        for (int i = 0; i < TITLE_LENGTH; i++) {
            titleChars[i] = file.readChar();
        }
        int end = TITLE_LENGTH;
        while (end > 0 && titleChars[end - 1] == ' ') {
            end--;
        }
        String title = new String(titleChars, 0, end);

        char type = file.readChar();
        long epochDay = file.readLong();
        int seasons = file.readInt();
        int episodes = file.readInt();

        try {
            return new BinaryCatalogRecord(code, title, type, LocalDate.ofEpochDay(epochDay),
                    seasons, episodes);
        } catch (IllegalArgumentException | DateTimeException e) {
            throw new IOException("Malformed binary catalogue " + input + ": invalid record "
                    + code, e);
        }
    }
}
