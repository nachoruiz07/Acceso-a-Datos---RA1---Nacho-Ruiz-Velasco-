package es.nachoruiz;

import es.nachoruiz.ficheros.AccesoFicheros;
import es.nachoruiz.modelo.Vehiculo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccesoFicherosTest {

    private final AccesoFicheros acceso = new AccesoFicheros();


    // Lista de vehículos que utilizaré en varias pruebas
    private List<Vehiculo> muestra() {

        return List.of(
                new Vehiculo("1234ABC", "Seat", "Ibiza", 2018, "Pendiente"),
                new Vehiculo("5678DEF", "Renault", "Clio", 2020, "Reparado"),
                new Vehiculo("9012GHI", "Ford", "Focus", 2017, "En revisión")
        );
    }


    // ========================== PRUEBA 1

    // Compruebo que puedo escribir y añadir líneas de texto
    @Test
    void escribirLineasSustituyeOAnade(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("registro.txt");

        // Escribo una línea
        acceso.escribirLineas(fichero, List.of("Primera línea"), false);

        // Añado otra sin borrar la anterior
        acceso.escribirLineas(fichero, List.of("Segunda línea"), true);

        assertEquals(
                List.of("Primera línea", "Segunda línea"),
                acceso.leerLineasEnMemoria(fichero)
        );

        // Sustituyo todo el contenido
        acceso.escribirLineas(fichero, List.of("Nuevo contenido"), false);

        assertEquals(1L, acceso.contarLineas(fichero));
    }


    // ========================== PRUEBA 2

    // Compruebo que el CSV se convierte en objetos Vehiculo
    @Test
    void leerCsvConvierteLineasEnVehiculos(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("vehiculos.csv");

        // Creo un CSV de prueba
        Files.write(fichero, List.of(
                "MATRICULA;MARCA;MODELO;AÑO;ESTADO",
                "1234ABC;Seat;Ibiza;2018;Pendiente",
                "5678DEF;Renault;Clio;2020;Reparado"
        ));

        // Leo el CSV
        List<Vehiculo> vehiculos = acceso.leerCsv(fichero);

        assertEquals(2, vehiculos.size());

        assertEquals("Seat", vehiculos.get(0).getMarca());

        assertEquals(2020, vehiculos.get(1).getAnio());
    }


    // ========================== PRUEBA 3

    // Compruebo que el binario guarda y recupera los vehículos
    @Test
    void binarioGuardaYRecuperaVehiculos(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("vehiculos.dat");

        // Escribo los tres vehículos
        acceso.escribirBinario(fichero, muestra());

        // Compruebo el tamaño fijo de los registros
        assertEquals(
                3L * AccesoFicheros.TAM_REGISTRO,
                Files.size(fichero)
        );

        // Leo los vehículos
        List<Vehiculo> recuperados = acceso.leerBinario(fichero);

        assertEquals(3, recuperados.size());

        assertEquals("1234ABC", recuperados.get(0).getMatricula());

        assertEquals("Renault", recuperados.get(1).getMarca());

        assertEquals(2017, recuperados.get(2).getAnio());
    }


    // ========================== PRUEBA 4

    // Compruebo que el acceso aleatorio modifica un registro concreto
    @Test
    void accesoAleatorioModificaSoloElAnio(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("vehiculos.dat");

        acceso.escribirBinario(fichero, muestra());

        long tamanoAntes = Files.size(fichero);

        // Cambio el año del segundo vehículo
        acceso.actualizarAnio(fichero, 1, 2022);

        // Compruebo el cambio
        assertEquals(2022, acceso.leerRegistro(fichero, 1).getAnio());

        // El primer vehículo no debe cambiar
        assertEquals(2018, acceso.leerRegistro(fichero, 0).getAnio());

        // El fichero mantiene su tamaño
        assertEquals(tamanoAntes, Files.size(fichero));
    }


    // ========================== PRUEBA 5

    // Compruebo que un índice fuera de rango produce un error
    @Test
    void indiceFueraDeRangoDaError(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("vehiculos.dat");

        acceso.escribirBinario(fichero, muestra());

        assertThrows(
                IllegalArgumentException.class,
                () -> acceso.leerRegistro(fichero, -1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> acceso.leerRegistro(fichero, 10)
        );
    }


    // ========================== PRUEBA 6

    // Compruebo que se detecta un fichero binario dañado
    @Test
    void ficheroBinarioDanadoDaError(@TempDir Path tmp)
            throws IOException {

        Path fichero = tmp.resolve("danado.dat");

        // Creo un fichero cuyo tamaño no coincide con los registros
        Files.write(
                fichero,
                new byte[AccesoFicheros.TAM_REGISTRO + 5]
        );

        assertThrows(
                IOException.class,
                () -> acceso.leerBinario(fichero)
        );
    }
}