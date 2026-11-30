# Acceso a Datos · RA1

Proyecto desarrollado para el módulo de **Acceso a Datos de 2.º de DAM**.

La temática elegida es un **taller mecánico**, donde se trabaja con información de vehículos, como su matrícula, marca, modelo, año y estado.

A lo largo de las actividades se utilizan diferentes formas de acceso a ficheros, lectura y escritura de XML, conversión de formatos, gestión de excepciones y pruebas automáticas.

El código Java se encuentra dentro de la carpeta `aad-ra1-nachoruiz`, mientras que las evidencias y la documentación Javadoc están en la carpeta principal del trabajo.

---

## AD-1.b · Valorar las formas de acceso (criterio b)

### 1. Comparación de las formas de acceso

| Forma de acceso | Ventajas | Inconvenientes | Cuándo utilizarla |
|---|---|---|---|
| Texto secuencial | Es fácil de leer y modificar. | Para buscar un dato concreto hay que recorrer el fichero. | Para archivos CSV o ficheros de texto sencillos. |
| Binario secuencial | Permite guardar los datos de forma compacta y leerlos rápidamente. | No se puede leer directamente con un editor de texto. | Para guardar muchos registros que se suelen leer completos. |
| Binario aleatorio | Permite acceder y modificar directamente un registro concreto. | Necesita que todos los registros tengan un tamaño fijo. | Para consultar o modificar registros individuales. |
| XML con DOM | Permite consultar y modificar fácilmente los elementos del XML. | Carga todo el documento en memoria. | Para trabajar con archivos XML pequeños o medianos. |

### 2. Forma de acceso elegida para mi proyecto

Para mi proyecto del taller mecánico elegiría el acceso binario aleatorio.  
Lo elegiría porque permite consultar directamente los registros de los vehículos.  
También puedo modificar un dato concreto, como el año, sin tener que volver a escribir todo el fichero.  
Aunque requiere que todos los registros tengan el mismo tamaño, me parece útil para gestionar los datos de los vehículos.

### 3. Resultados del BenchmarkLectura

He ejecutado `BenchmarkLectura` en mi ordenador utilizando un fichero de **200.000 líneas**, con un tamaño aproximado de **10,2 MB**.

Los resultados obtenidos han sido los siguientes:

| Método de lectura | Tiempo (mediana) |
|---|---:|
| `BufferedReader` | 39 ms |
| `Files.readAllLines()` | 21 ms |
| `Files.lines()` | 28 ms |
| `Scanner.nextLine()` | 131 ms |

En esta prueba, el método más rápido ha sido `Files.readAllLines()`, mientras que el más lento ha sido `Scanner.nextLine()`.

### 4. ¿Por qué esta medición no es definitiva?

Esta medición no es definitiva porque los resultados dependen del ordenador donde se ejecuta.  
También pueden variar según la memoria disponible, la velocidad del disco y los programas que estén abiertos.  
Además, el tamaño del fichero puede influir en los tiempos de lectura.  
Por eso, estos resultados sirven para comparar los métodos, pero no significan que uno sea siempre el más rápido.

### 5. Evidencias

- `evidencias/AD-1.b_aleatorio.png`: vehículo antes y después de modificar su año mediante acceso aleatorio.
- `evidencias/AD-1.b_benchmark.png`: resultados de las pruebas de velocidad de lectura.

---

## AD-1.c · Leer XML (criterio c)

### ¿Qué técnica elegiría para leer un XML de 2 GB?

Para leer un fichero XML de 2 GB elegiría **SAX**.

Utilizaría esta técnica porque permite leer el fichero poco a poco, sin necesidad de cargar todo el documento en memoria.

En cambio, DOM carga el XML completo en memoria, por lo que un fichero tan grande podría consumir demasiados recursos.

Por eso, considero que SAX sería una opción más adecuada para trabajar con archivos XML de gran tamaño.

---

## AD-1.e · Convertir XML (criterio e)

### ¿Cuándo utilizaría cada formato de salida?

Utilizaría **HTML** para mostrar los vehículos del taller en una página web, mediante una tabla ordenada y fácil de consultar.

Utilizaría **CSV** para abrir los datos en una hoja de cálculo, como LibreOffice Calc, y trabajar con ellos.

Utilizaría **JSON** para intercambiar la información de los vehículos con otras aplicaciones o servicios.

Cada formato tiene una utilidad diferente, por lo que elegiría uno u otro según lo que necesitara hacer con los datos.

---

## AD-1.f · Gestionar excepciones (criterio f)

### ¿Por qué están ordenados así los catch?

He ordenado los `catch` desde las excepciones más específicas hasta las más generales.

Por ejemplo, `NoSuchFileException` va antes que `IOException`, porque la primera hereda de la segunda.

También he colocado `SAXParseException` antes que `SAXException` y `NumberFormatException` antes que `IllegalArgumentException`.

Si cambiara ese orden y pusiera primero las excepciones generales, Java detectaría que algunos `catch` específicos nunca podrían ejecutarse y daría un error de compilación.

Por último, he dejado `Exception` al final para gestionar cualquier otra excepción que no se haya tratado anteriormente.

---

## AD-1.g · Probar y documentar (criterio g)

### 1. Pruebas automáticas con JUnit

He creado pruebas automáticas utilizando **JUnit** para comprobar que las diferentes clases del proyecto funcionan correctamente.

Las pruebas están repartidas entre las siguientes partes:

- Gestión de ficheros.
- Formas de acceso a los datos.
- Lectura de XML.
- Escritura de XML.
- Conversión de XML a otros formatos.

También he incluido pruebas de errores utilizando `assertThrows`, para comprobar que el programa detecta correctamente situaciones como archivos inexistentes, XML mal formados o datos incorrectos.

En las pruebas que crean o modifican archivos he utilizado `@TempDir`, que permite trabajar con directorios temporales sin modificar los datos originales del proyecto.

### 2. Plan de pruebas

| ID | Prueba | Resultado esperado |
|---|---|---|
| P-01 | Crear directorios | Se crean correctamente las carpetas indicadas. |
| P-02 | Crear un fichero que ya existe | Se produce `FileAlreadyExistsException`. |
| P-03 | Leer un archivo CSV | Se recuperan correctamente los objetos `Vehiculo`. |
| P-04 | Escribir y leer un fichero binario | Los vehículos se guardan y recuperan sin perder datos. |
| P-05 | Modificar un registro mediante acceso aleatorio | Se modifica el año del vehículo indicado sin alterar los demás registros. |
| P-06 | Leer XML con DOM y SAX | Las dos técnicas devuelven los mismos vehículos. |
| P-07 | Buscar vehículos mediante XPath | Se encuentran los vehículos que cumplen las condiciones. |
| P-08 | Leer un XML mal formado | Se produce una excepción de lectura XML. |
| P-09 | Leer un XML con DOCTYPE | El analizador seguro rechaza el documento. |
| P-10 | Leer un año con formato incorrecto | Se produce `NumberFormatException`. |
| P-11 | Escribir XML con DOM y StAX | Se generan archivos XML que pueden leerse correctamente. |
| P-12 | Añadir un vehículo con matrícula repetida | Se produce `IllegalArgumentException`. |
| P-13 | Modificar y eliminar vehículos de un XML | Los cambios se guardan correctamente. |
| P-14 | Convertir XML a HTML | Se genera una página HTML con la tabla de vehículos. |
| P-15 | Convertir XML a CSV | Se genera un CSV con cabecera y los datos de los vehículos. |
| P-16 | Convertir XML a JSON | Se genera un JSON con los vehículos y los textos correctamente escapados. |

### 3. Resultados de las pruebas

He ejecutado todas las pruebas JUnit desde IntelliJ IDEA.

**Resultado obtenido: 30 pruebas ejecutadas y 30 superadas correctamente.**

Las pruebas están organizadas en cinco clases:

| Clase de prueba | Número de pruebas | Resultado |
|---|---:|---|
| `GestorFicherosTest` | 3 | Correcto |
| `AccesoFicherosTest` | 6 | Correcto |
| `LectorXMLTest` | 9 | Correcto |
| `EscritorXMLTest` | 7 | Correcto |
| `ConversorXMLTest` | 5 | Correcto |
| **Total** | **30** | **30 superadas** |

La ejecución ha terminado con `exit code 0`, sin errores.

### 4. Cobertura de código

He utilizado la herramienta de cobertura de IntelliJ IDEA para comprobar qué partes del código se ejecutan durante las pruebas.

La cobertura permite conocer el porcentaje de código que ha sido recorrido por las pruebas automáticas.

| Clase | Cobertura obtenida |
|---|---|
| `GestorFicheros` | Pendiente de introducir |
| `AccesoFicheros` | Pendiente de introducir |
| `LectorXML` | Pendiente de introducir |
| `EscritorXML` | Pendiente de introducir |
| `ConversorXML` | Pendiente de introducir |

Los porcentajes se obtienen ejecutando las pruebas mediante la opción **Run with Coverage** de IntelliJ.

### 5. Documentación Javadoc

He utilizado comentarios Javadoc para documentar los métodos públicos de las clases del proyecto.

Estos comentarios permiten explicar qué hace cada método, qué parámetros recibe, qué devuelve y qué excepciones puede lanzar.

Después he generado la documentación con la herramienta Javadoc de Java.

La documentación generada se encuentra en la carpeta `javadoc`, situada en la raíz del trabajo, junto al README.

Para consultarla, se puede abrir el archivo:

`javadoc/index.html`

De esta forma es posible consultar las clases y sus métodos desde un navegador.

### 6. Requisitos para ejecutar el proyecto

Para ejecutar la aplicación es necesario disponer de:

- **Java JDK 25**.
- **Maven**.
- **IntelliJ IDEA** o un entorno compatible con Java.

El proyecto Maven se encuentra en la carpeta:

`aad-ra1-nachoruiz/`

### 7. Instrucciones para ejecutar la aplicación

1. Abrir la carpeta `aad-ra1-nachoruiz` como proyecto Maven en IntelliJ IDEA.
2. Comprobar que Maven ha cargado correctamente las dependencias del archivo `pom.xml`.
3. Configurar el directorio de trabajo para que apunte a `aad-ra1-nachoruiz`, donde están las carpetas `datos`, `src` y `xslt`.
4. Abrir la clase `Main` correspondiente a la actividad que se quiera ejecutar.
5. Pulsar el botón **Run** de IntelliJ.

Las clases principales permiten ejecutar las distintas actividades del proyecto de forma independiente.

### 8. Instrucciones para ejecutar las pruebas

Las clases de prueba se encuentran en:

`aad-ra1-nachoruiz/src/test/java/`

Para ejecutarlas desde IntelliJ IDEA:

1. Abrir la carpeta `src/test/java` del proyecto Maven.
2. Hacer clic derecho sobre ella.
3. Seleccionar **Run 'All Tests'**.
4. Comprobar que las pruebas terminan correctamente y aparecen en verde.

También se pueden ejecutar desde una terminal.

Primero hay que situarse dentro de la carpeta del proyecto Maven:

```bash
cd aad-ra1-nachoruiz
```

Después se ejecuta:

```bash
mvn test
```

### 9. Instrucciones para comprobar la cobertura

Para obtener la cobertura desde IntelliJ IDEA:

1. Hacer clic derecho sobre `src/test/java`.
2. Seleccionar **Run 'All Tests' with Coverage**.
3. Esperar a que terminen las pruebas.
4. Abrir el informe de cobertura para consultar los porcentajes de las clases.

### 10. Instrucciones para consultar Javadoc

La documentación se ha generado desde IntelliJ IDEA utilizando:

**Tools → Generate JavaDoc**

Los archivos generados se han guardado en la carpeta `javadoc`, situada en la raíz del trabajo.

Para consultar la documentación, hay que abrir en un navegador el archivo:

`javadoc/index.html`

### 11. Evidencias

Las capturas de esta actividad se encuentran en la carpeta `evidencias`, situada en la raíz del trabajo.

- `evidencias/AD-1.g_pruebas.png`: ejecución de las 30 pruebas JUnit en verde.
- `evidencias/AD-1.g_cobertura.png`: informe de cobertura de las clases del proyecto.
- `evidencias/AD-1.g_javadoc.png`: documentación Javadoc abierta en el navegador.