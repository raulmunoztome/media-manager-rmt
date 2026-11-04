package cat.institutmarianao.mediamanager.persistence.xml;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import cat.institutmarianao.mediamanager.model.Episode;
import cat.institutmarianao.mediamanager.model.Season;
import cat.institutmarianao.mediamanager.model.Series;

/**
 * Student exercise for importing series_stax.xml using StAX.
 * File access must use traditional Java I/O. This class does not manage a Catalog.
 */
public class StaxSeriesImporter {
	private List<Series> llistaSeries = new ArrayList<>();
	XMLInputFactory factory = XMLInputFactory.newInstance();

	/**
	 * Creates a stateless importer without opening any files.
	 */
	public StaxSeriesImporter() {
	}

	/**
	 * Imports the source using StAX, as required by Task 1.
	 * (pon aquí el Javadoc original del enunciado)
	 */
	public List<Series> importSeries(File input) throws IOException {
		Objects.requireNonNull(input, "input");
		llistaSeries = new ArrayList<>();

		factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
		factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);

		XMLStreamReader reader = null;
		try (FileInputStream fis = new FileInputStream(input)) {
			reader = factory.createXMLStreamReader(fis, "UTF-8");

			StringBuilder text = new StringBuilder();

			// Datos del show actual
			String titulo = null, director = null, genero = null, plataforma = null, estreno = null;
			List<Season> temporadas = new ArrayList<>();
			Season temporadaActual = null;

			// Datos del episodio actual
			boolean dinsEpisodi = false;
			String numEpisodi = null, minutsEpisodi = null, titolEpisodi = null;

			while (reader.hasNext()) {
				int event = reader.next();
				switch (event) {
				case XMLStreamConstants.START_ELEMENT:
					// Netejar el contingut de text acumulat
					text.setLength(0);

					switch (reader.getLocalName()) {
					case "show":
						estreno = reader.getAttributeValue(null, "premiere");
						titulo = null;
						director = null;
						genero = null;
						plataforma = null;
						temporadas = new ArrayList<>();
						break;
					case "details":
						genero = reader.getAttributeValue(null, "genre");
						plataforma = reader.getAttributeValue(null, "platform");
						break;
					case "season":
						temporadaActual = new Season(
								Integer.parseInt(reader.getAttributeValue(null, "number")));
						break;
					case "episode":
						dinsEpisodi = true;
						numEpisodi = reader.getAttributeValue(null, "number");
						minutsEpisodi = reader.getAttributeValue(null, "minutes");
						titolEpisodi = null;
						break;
					}
					break;

				case XMLStreamConstants.CHARACTERS:
					// Acumular el text dins l'element actual
					text.append(reader.getText());
					break;

				case XMLStreamConstants.END_ELEMENT:
					String value = text.toString().trim();

					switch (reader.getLocalName()) {
					case "title":
						// Dins d'un episodi és el títol de l'episodi; si no, el del show
						if (dinsEpisodi) {
							titolEpisodi = value;
						} else {
							titulo = value;
						}
						break;
					case "director":
						director = value;
						break;
					case "episode":
						temporadaActual.addEpisode(new Episode(Integer.parseInt(numEpisodi), titolEpisodi,
								Integer.parseInt(minutsEpisodi)));
						dinsEpisodi = false;
						break;
					case "season":
						temporadas.add(temporadaActual);
						temporadaActual = null;
						break;
					case "show":
						Series serie = new Series(titulo, director, genero, LocalDate.parse(estreno),
								plataforma);
						for (Season temporada : temporadas) {
							serie.addSeason(temporada);
						}
						llistaSeries.add(serie);
						break;
					}
					text.setLength(0);
					break;

				default:
					// Altres esdeveniments no gestionats
					break;
				}
			}
		} catch (XMLStreamException | RuntimeException e) {
			throw new IOException("Error leyendo el XML: " + input.getPath(), e);
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (XMLStreamException e) {
					// no hay nada más que hacer
				}
			}
		}
		return llistaSeries;
	}
}