package es.nachoruiz;

import es.nachoruiz.ficheros.GestorFicheros;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GestorFicherosTest {

    // Creo el gestor que voy a probar
    private final GestorFicheros gestor = new GestorFicheros();


    // ========================== PRUEBA 1

    // Compruebo que se crean directorios
    @Test
    void crearDirectorioCreaLosIntermedios(@TempDir Path tmp)
            throws IOException {

        // Preparo una ruta dentro de una carpeta temporal
        Path destino = tmp.resolve("taller/reparaciones/2026");

        // Ejecuto el método
        gestor.crearDirectorio(destino);

        // Compruebo que el directorio existe
        assertTrue(Files.isDirectory(destino));
    }


    // ========================== PRUEBA 2

    // Compruebo que no puedo crear dos veces el mismo fichero
    @Test
    void crearFicheroExistenteDaError(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("vehiculos.txt");

        // Creo el fichero por primera vez
        gestor.crearFichero(fichero);

        assertTrue(Files.exists(fichero));

        // Compruebo que crear el mismo fichero otra vez da error
        assertThrows(
                FileAlreadyExistsException.class,
                () -> gestor.crearFichero(fichero)
        );
    }


    // ========================== PRUEBA 3

    // Compruebo que una ruta no puede salir del directorio permitido
    @Test
    void resolverSeguroRechazaRutasExternas(@TempDir Path tmp) {

        // Esta ruta está dentro del directorio permitido
        Path correcta = gestor.resolverSeguro(
                tmp, "taller/vehiculos.txt"
        );

        assertTrue(correcta.startsWith(
                tmp.toAbsolutePath().normalize()
        ));

        // Esta ruta intenta salir del directorio
        assertThrows(
                IllegalArgumentException.class,
                () -> gestor.resolverSeguro(tmp, "../fuera.txt")
        );
    }
}