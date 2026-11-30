package es.nachoruiz;

import es.nachoruiz.modelo.Vehiculo;
import es.nachoruiz.xml.EscritorXML;
import es.nachoruiz.xml.LectorXml;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class EscritorXMLTest {

    private final EscritorXML escritor = new EscritorXML();
    private final LectorXml lector = new LectorXml();


    // Lista de vehículos para las pruebas
    private List<Vehiculo> muestra() {

        return List.of(
                new Vehiculo("1234ABC", "Seat", "Ibiza", 2018, "Pendiente"),
                new Vehiculo("5678DEF", "Renault", "Clio", 2020, "Reparado")
        );
    }


    // ========================== PRUEBA 1

    // Compruebo que DOM escribe un XML que se puede leer
    @Test
    void escribirConDomYLeer(@TempDir Path tmp) throws Exception {

        Path fichero = tmp.resolve("vehiculos-dom.xml");

        escritor.escribirConDom(
                fichero,
                LocalDate.of(2026, 11, 30),
                muestra()
        );

        List<Vehiculo> recuperados = lector.leerConDom(fichero);

        assertEquals(2, recuperados.size());

        assertEquals("Seat", recuperados.get(0).getMarca());

        assertEquals("Renault", recuperados.get(1).getMarca());
    }


    // ========================== PRUEBA 2

    // Compruebo que StAX escribe un XML que se puede leer
    @Test
    void escribirConStaxYLeer(@TempDir Path tmp) throws Exception {

        Path fichero = tmp.resolve("vehiculos-stax.xml");

        escritor.escribirConStax(
                fichero,
                LocalDate.of(2026, 11, 30),
                muestra()
        );

        List<Vehiculo> recuperados = lector.leerConSax(fichero);

        assertEquals(2, recuperados.size());

        assertEquals("1234ABC", recuperados.get(0).getMatricula());

        assertEquals(2020, recuperados.get(1).getAnio());
    }


    // ========================== PRUEBA 3

    // Compruebo que los caracteres especiales se guardan bien
    @Test
    void caracteresEspecialesSeEscapan(@TempDir Path tmp)
            throws Exception {

        Path fichero = tmp.resolve("especial.xml");

        Vehiculo especial = new Vehiculo(
                "1357STU",
                "Citroen",
                "C3",
                2023,
                "Revisión <Premium> & \"Completa\""
        );

        escritor.escribirConDom(
                fichero,
                LocalDate.of(2026, 11, 30),
                List.of(especial)
        );

        String contenido = Files.readString(fichero);

        // Compruebo cómo se han guardado los caracteres
        assertTrue(contenido.contains("&lt;Premium&gt;"));

        assertTrue(contenido.contains("&amp;"));

        // Compruebo que se pueden leer de nuevo
        assertEquals(
                especial.getEstado(),
                lector.leerConDom(fichero).get(0).getEstado()
        );
    }


    // ========================== PRUEBA 4

    // Compruebo que puedo añadir un vehículo
    @Test
    void anadirVehiculoFunciona(@TempDir Path tmp)
            throws Exception {

        Path fichero = tmp.resolve("vehiculos.xml");

        escritor.escribirConDom(
                fichero,
                LocalDate.now(),
                muestra()
        );

        Vehiculo nuevo = new Vehiculo(
                "9012GHI", "Ford", "Focus", 2017, "En revisión"
        );

        escritor.anadirVehiculo(fichero, nuevo);

        assertEquals(3, lector.leerConDom(fichero).size());

        assertEquals(
                "Ford",
                lector.leerConDom(fichero).get(2).getMarca()
        );
    }


    // ========================== PRUEBA 5

    // Compruebo que no se permiten matrículas repetidas
    @Test
    void matriculaRepetidaDaError(@TempDir Path tmp)
            throws Exception {

        Path fichero = tmp.resolve("vehiculos.xml");

        escritor.escribirConDom(
                fichero,
                LocalDate.now(),
                muestra()
        );

        Vehiculo repetido = new Vehiculo(
                "1234ABC", "Ford", "Focus", 2019, "Pendiente"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> escritor.anadirVehiculo(fichero, repetido)
        );

        // El XML debe conservar los dos vehículos originales
        assertEquals(2, lector.leerConDom(fichero).size());
    }


    // ========================== PRUEBA 6

    // Compruebo que puedo modificar y eliminar vehículos
    @Test
    void modificarYEliminarVehiculos(@TempDir Path tmp)
            throws Exception {

        Path fichero = tmp.resolve("vehiculos.xml");

        escritor.escribirConDom(
                fichero,
                LocalDate.now(),
                muestra()
        );

        // Modifico el año del Seat Ibiza
        assertTrue(
                escritor.actualizarAnio(fichero, "1234ABC", 2022)
        );

        assertEquals(
                2022,
                lector.buscarPorMatricula(fichero, "1234ABC").getAnio()
        );

        // Elimino el Renault Clio
        assertTrue(
                escritor.eliminarVehiculo(fichero, "5678DEF")
        );

        assertEquals(1, lector.leerConDom(fichero).size());

        assertNull(
                lector.buscarPorMatricula(fichero, "5678DEF")
        );
    }


    // ========================== PRUEBA 7

    // Compruebo que no quedan temporales después de escribir
    @Test
    void noQuedanFicherosTemporales(@TempDir Path tmp)
            throws Exception {

        Path fichero = tmp.resolve("vehiculos.xml");

        escritor.escribirConDom(
                fichero,
                LocalDate.now(),
                muestra()
        );

        // En la carpeta solo debe quedar el XML generado
        try (Stream<Path> archivos = Files.list(tmp)) {

            assertEquals(1L, archivos.count());

        }
    }
}