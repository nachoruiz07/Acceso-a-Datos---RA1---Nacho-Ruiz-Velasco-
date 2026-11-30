package es.nachoruiz;

import es.nachoruiz.modelo.Vehiculo;
import es.nachoruiz.xml.LectorXml;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.SAXException;

import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LectorXMLTest {

    private final LectorXml lector = new LectorXml();

    // XML original de nuestro taller
    private static final Path XML = Path.of("datos", "vehiculos.xml");


    // ========================== PRUEBA 1

    // Compruebo que DOM lee los seis vehículos
    @Test
    void domLeeLosSeisVehiculos() throws Exception {

        List<Vehiculo> vehiculos = lector.leerConDom(XML);

        assertEquals(6, vehiculos.size());

        assertEquals("1234ABC", vehiculos.get(0).getMatricula());

        assertEquals("Seat", vehiculos.get(0).getMarca());
    }


    // ========================== PRUEBA 2

    // Compruebo que DOM y SAX devuelven los mismos datos
    @Test
    void domYSaxDevuelvenLoMismo() throws Exception {

        List<Vehiculo> dom = lector.leerConDom(XML);
        List<Vehiculo> sax = lector.leerConSax(XML);

        assertEquals(dom.size(), sax.size());

        for (int i = 0; i < dom.size(); i++) {

            assertEquals(
                    dom.get(i).getMatricula(),
                    sax.get(i).getMatricula()
            );

            assertEquals(
                    dom.get(i).getMarca(),
                    sax.get(i).getMarca()
            );

            assertEquals(
                    dom.get(i).getAnio(),
                    sax.get(i).getAnio()
            );

            assertEquals(
                    dom.get(i).getModelo(),
                    sax.get(i).getModelo()
            );

            assertEquals(
                    dom.get(i).getEstado(),
                    sax.get(i).getEstado()
            );
        }
    }


    // ========================== PRUEBA 3

    // Compruebo que XML interpreta correctamente &amp;
    @Test
    void xmlInterpretaCaracterEspecial() throws Exception {

        List<Vehiculo> vehiculos = lector.leerConDom(XML);

        assertEquals(
                "Revisión & limpieza",
                vehiculos.get(5).getEstado()
        );
    }


    // ========================== PRUEBA 4

    // Compruebo una búsqueda XPath por matrícula
    @Test
    void xpathBuscaPorMatricula() throws Exception {

        Vehiculo vehiculo = lector.buscarPorMatricula(XML, "9012GHI");

        assertNotNull(vehiculo);

        assertEquals("Ford", vehiculo.getMarca());

        assertEquals("Focus", vehiculo.getModelo());
    }


    // ========================== PRUEBA 5

    // Compruebo una búsqueda XPath con condición numérica
    @Test
    void xpathFiltraPorAnio() throws Exception {

        List<Vehiculo> vehiculos =
                lector.filtrarPorAnioMinimo(XML, 2019);

        assertEquals(3, vehiculos.size());

        for (Vehiculo v : vehiculos) {

            assertTrue(v.getAnio() > 2019);

        }
    }


    // ========================== PRUEBA 6

    // Compruebo que un XML mal formado produce una excepción
    @Test
    void xmlMalFormadoDaError(@TempDir Path tmp) throws Exception {

        Path fichero = tmp.resolve("malformado.xml");

        Files.writeString(
                fichero,
                "<taller><vehiculo></taller>"
        );

        assertThrows(
                SAXException.class,
                () -> lector.leerConDom(fichero)
        );
    }


    // ========================== PRUEBA 7

    // Compruebo que el analizador rechaza DOCTYPE
    @Test
    void doctypeSeRechaza(@TempDir Path tmp) throws Exception {

        Path fichero = tmp.resolve("doctype.xml");

        Files.writeString(
                fichero,
                """
                <?xml version="1.0"?>
                <!DOCTYPE taller [
                    <!ENTITY prueba "texto">
                ]>
                <taller></taller>
                """
        );

        assertThrows(
                SAXException.class,
                () -> lector.leerConDom(fichero)
        );
    }


    // ========================== PRUEBA 8

    // Compruebo que un año escrito como texto produce un error
    @Test
    void anioIncorrectoDaError(@TempDir Path tmp) throws Exception {

        Path fichero = tmp.resolve("anio-incorrecto.xml");

        Files.writeString(
                fichero,
                """
                <taller>
                    <vehiculo matricula="1234ABC">
                        <marca>Seat</marca>
                        <modelo>Ibiza</modelo>
                        <anio>incorrecto</anio>
                        <estado>Pendiente</estado>
                    </vehiculo>
                </taller>
                """
        );

        assertThrows(
                NumberFormatException.class,
                () -> lector.leerConDom(fichero)
        );
    }


    // ========================== PRUEBA 9

    // Compruebo que un fichero inexistente produce un error
    @Test
    void ficheroInexistenteDaError(@TempDir Path tmp) {

        Path fichero = tmp.resolve("no-existe.xml");

        assertThrows(
                NoSuchFileException.class,
                () -> lector.leerConDom(fichero)
        );
    }
}