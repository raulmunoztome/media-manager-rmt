package cat.institutmarianao.mediamanager.persistence.text;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;

import cat.institutmarianao.mediamanager.model.MediaContent;
import cat.institutmarianao.mediamanager.persistence.ExerciseNotImplementedException;

/**
 * Student exercise for generating list.txt using sequential text output. The
 * class is independent of Main and must use traditional Java I/O.
 */
public class TextCatalogExporter {
	/**
	 * Creates a stateless exporter without opening any files.
	 */
	public TextCatalogExporter() {
	}

	/**
	 * Replaces the requested file with the catalogue representation for Task 3.
	 * Write only code, title and director separated by semicolons, one content per
	 * line. Sort all contents together by ascending title, ignoring case, then by
	 * ascending internal code for equal titles.
	 *
	 * <p>
	 * Receive already-coded objects and preserve their values, relationships and
	 * original collection orders. Write UTF-8 using traditional Java I/O, close
	 * resources, and do not print to the console. Replace previous output
	 * completely; do not append. The caller creates missing parent directories.
	 *
	 * @param output   destination file; never null
	 * @param contents non-null catalogue collection with non-null, coded objects
	 * @throws NullPointerException            if an argument or content is null
	 *                                         after implementation
	 * @throws IllegalArgumentException        if contents contain unassigned codes
	 * @throws IOException                     if output, configuration or
	 *                                         serialization fails; preserve the
	 *                                         cause and useful file context
	 * @throws ExerciseNotImplementedException while this exercise is unfinished
	 */
	public void exportCatalog(File output, Collection<? extends MediaContent> contents) throws IOException {

		List<MediaContent> listaOrdenada = new ArrayList<>(contents);

		listaOrdenada.sort(Comparator.comparing(MediaContent::getTitle, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(MediaContent::getCode));

		try (Writer writer = new OutputStreamWriter(new FileOutputStream(output), StandardCharsets.UTF_8)) {

			// Recorremos la lista ya ordenada
			for (MediaContent content : listaOrdenada) {
				// Construyes la línea con los datos que tú quieras
				String linea = content.getCode() + ";" + content.getTitle() + ";" + content.getDirector();

				// La escribes en el archivo y añades el salto de línea
				writer.write(linea + System.lineSeparator());
			}

		}
	}
}
