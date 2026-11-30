package es.nachoruiz;

import es.nachoruiz.xml.ConversorXML;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConversorXMLTest {

    private final ConversorXML conversor = new ConversorXML();

    // XML y hojas XSLT de nuestro proyecto
    private static final Path XML = Path.of("datos", "vehiculos.xml");

    private static final Path XSL_HTML =
            Path.of("xslt", "vehiculos-html.xsl");

    private static final Path XSL_CSV =
            Path.of("xslt", "vehiculos-csv.xsl");


    // ========================== PRUEBA 1

    // Compruebo que XSLT genera una página HTML con la tabla
    @Test
    void xmlAHtmlGeneraTabla(@TempDir Path tmp) throws Exception {

        Path html = tmp.resolve("vehiculos.html");

        conversor.transformar(XML, XSL_HTML, html);

        String contenido = Files.readString(html);

        assertTrue(contenido.contains("<table>"));

        assertTrue(contenido.contains("Seat"));

        assertTrue(contenido.contains("Ford"));

        // Compruebo el formato condicional
        assertTrue(contenido.contains("pendiente"));
    }


    // ========================== PRUEBA 2

    // Compruebo que el CSV tiene cabecera y seis vehículos
    @Test
    void xmlACsvGeneraCabecera(@TempDir Path tmp) throws Exception {

        Path csv = tmp.resolve("vehiculos.csv");

        conversor.transformar(XML, XSL_CSV, csv);

        List<String> lineas = Files.readAllLines(csv);

        // Una cabecera y seis vehículos
        assertEquals(7, lineas.size());

        assertEquals(
                "MATRICULA;MARCA;MODELO;AÑO;ESTADO",
                lineas.get(0)
        );

        assertTrue(lineas.get(1).contains("1234ABC"));
    }


    // ========================== PRUEBA 3

    // Compruebo que se genera el JSON con los vehículos
    @Test
    void xmlAJsonGeneraVehiculos(@TempDir Path tmp)
            throws Exception {

        Path json = tmp.resolve("vehiculos.json");

        conversor.aJson(XML, json);

        String contenido = Files.readString(json);

        assertTrue(contenido.contains("\"vehiculos\""));

        assertTrue(contenido.contains("\"matricula\""));

        assertTrue(contenido.contains("1234ABC"));

        assertTrue(contenido.contains("Seat"));
    }


    // ========================== PRUEBA 4

    // Compruebo que las comillas y las barras se escapan en JSON
    @Test
    void escaparJsonProtegeCaracteres() {

        assertEquals(
                "dice \\\"hola\\\"",
                ConversorXML.escaparJson("dice \"hola\"")
        );

        assertEquals(
                "a\\\\b",
                ConversorXML.escaparJson("a\\b")
        );

        assertEquals(
                "linea1\\nlinea2",
                ConversorXML.escaparJson("linea1\nlinea2")
        );
    }


    // ========================== PRUEBA 5

    // Compruebo que una hoja XSLT inexistente produce un error
    @Test
    void hojaXsltInexistenteDaError(@TempDir Path tmp) {

        Path html = tmp.resolve("vehiculos.html");

        Path hojaInexistente = tmp.resolve("no-existe.xsl");

        assertThrows(
                Exception.class,
                () -> conversor.transformar(XML, hojaInexistente, html)
        );
    }
}