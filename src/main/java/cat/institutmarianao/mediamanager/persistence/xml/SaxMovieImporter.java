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

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import cat.institutmarianao.mediamanager.model.Movie;

/**
 * Student exercise for importing films_sax.xml using SAX.
 * File access must use traditional Java I/O. This class does not manage a Catalog.
 */
public class SaxMovieImporter extends DefaultHandler {
	private List<Movie> listado;
	private Movie peliculaActual;
	private StringBuilder contingut;

	// Datos de la película que se está leyendo (Movie no tiene constructor vacío)
	private String titulo, director, genero, plataforma, estreno, minutos;
	// Apartado en el que estamos: creators, classification o availability
	private String seccion;

	/**
	 * Creates a stateless importer without opening any files.
	 */
	public SaxMovieImporter() {
	}

	@Override
	public void startDocument() throws SAXException {
		listado = new ArrayList<>();
		contingut = new StringBuilder();
		peliculaActual = null;
		seccion = null;
	}

	@Override
	public void endDocument() throws SAXException {
		// acabem de processar el document
		// En aquest cas no cal fer res especial
	}

	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes)
			throws SAXException {
		contingut.setLength(0);
		switch (qName.toLowerCase()) {
		case "film":
			titulo = attributes.getValue("name");
			estreno = attributes.getValue("released");
			director = null;
			genero = null;
			plataforma = null;
			minutos = null;
			seccion = null;
			break;
		case "creators":
		case "classification":
		case "availability":
			seccion = qName.toLowerCase();
			break;
		case "footage":
			minutos = attributes.getValue("minutes");
			break;
		}
	}

	@Override
	public void characters(char[] ch, int start, int length) throws SAXException {
		// acumulem el contingut dels elements ja que poden venir en diversos fragments
		contingut.append(ch, start, length);
	}

	@Override
	public void endElement(String uri, String localName, String qName) throws SAXException {
		String dades = contingut.toString().trim();
		switch (qName.toLowerCase()) {
		case "name":
			if (seccion != null) {
				switch (seccion) {
				case "creators":
					director = dades;
					break;
				case "classification":
					genero = dades;
					break;
				case "availability":
					plataforma = dades;
					break;
				}
			}
			break;
		case "creators":
		case "classification":
		case "availability":
			seccion = null;
			break;
		case "film":
			try {
				peliculaActual = new Movie(titulo, director, genero, LocalDate.parse(estreno), plataforma,
						Integer.parseInt(minutos));
			} catch (RuntimeException e) {
				throw new SAXException("Película inválida (" + titulo + "): " + e.getMessage(), e);
			}
			listado.add(peliculaActual);
			peliculaActual = null;
			break;
		}
		contingut.setLength(0);
	}

	/**
	 * Imports the source using SAX, as required by Task 1.
	 * (pon aquí el Javadoc original del enunciado)
	 */
	public List<Movie> importMovies(File input) throws IOException {
		Objects.requireNonNull(input, "input");

		try (InputStream is = new BufferedInputStream(new FileInputStream(input))) {
			SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
			InputSource source = new InputSource(is);
			source.setEncoding("UTF-8");
			parser.parse(source, this);
		} catch (SAXException | ParserConfigurationException e) {
			throw new IOException("Error leyendo el XML: " + input.getPath(), e);
		}
		return listado;
	}
}