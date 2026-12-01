package UNAM.ICO;

import UNAM.ICO.busqueda.AStar;
import UNAM.ICO.busqueda.BFS;
import UNAM.ICO.busqueda.BFSHash;
import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.busqueda.Dijkstra;
import UNAM.ICO.generacion.Escenario;
import UNAM.ICO.generacion.ExportadorImagen;
import UNAM.ICO.generacion.GeneradorKruskal;
import UNAM.ICO.generacion.SelectorInicioFin;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.GrafoLaberinto;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.vista.VisualizadorAscii;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

/**
 * Interfaz de consola: el usuario elige el tamaño, la semilla y el inicio y fin (manual o al azar),
 * y compara los algoritmos de búsqueda sobre el mismo laberinto, con matriz o con grafo.
 */
public final class ModoInteractivo {

    private static final int ANCHO_MAXIMO_ASCII = 61;   // columnas máximas para dibujar en consola

    private final Scanner entrada;
    private final PrintStream salida;

    public ModoInteractivo(InputStream entrada, PrintStream salida) {
        this.entrada = new Scanner(entrada, "UTF-8");
        this.salida = salida;
    }

    public void ejecutar() {
        salida.println("=== Laberintos: generación y búsqueda de la ruta óptima ===");
        try {
            do {
                sesion();
            } while (confirmar("¿Generar otro laberinto?"));
        } catch (NoSuchElementException finDeEntrada) {
            salida.println("\nEntrada terminada.");
        }
        salida.println("Hasta luego.");
    }

    private void sesion() {
        int filas = leerEntero("Filas de la matriz (impar, mínimo " + GeneradorKruskal.TAMANO_MINIMO + ")", 31,
                v -> v >= GeneradorKruskal.TAMANO_MINIMO && v % 2 == 1);
        int columnas = leerEntero("Columnas de la matriz (impar, mínimo " + GeneradorKruskal.TAMANO_MINIMO + ")", 31,
                v -> v >= GeneradorKruskal.TAMANO_MINIMO && v % 2 == 1);
        long semilla = leerSemilla();
        int ciclos = leerEntero("Porcentaje de ciclos extra (0 a 100)", 10, v -> v >= 0 && v <= 100);

        int[][] matriz = new GeneradorKruskal(ciclos).generarEnteros(filas, columnas, semilla);
        salida.println("\nLaberinto generado (semilla " + semilla + ", " + filas + "x" + columnas + "). Pared = ##, número = costo.");
        if (columnas <= ANCHO_MAXIMO_ASCII) {
            salida.println(VisualizadorAscii.dibujar(Escenario.matrizDesde(matriz)));
        } else {
            salida.println("(Es demasiado ancho para la consola; se puede guardar como imagen PNG al final.)");
        }

        Celda[] puntos = elegirPuntos(matriz, new Random(semilla));
        Escenario escenario = new Escenario(matriz, puntos[0], puntos[1]);
        salida.println("Inicio: " + escenario.inicio() + " | Fin: " + escenario.fin());

        boolean usarGrafo = leerOpcion("Representación: 1) matriz  2) grafo", 1, 2) == 2;
        Laberinto laberinto = usarGrafo ? GrafoLaberinto.desde(escenario.laberinto()) : escenario.laberinto();
        salida.println("Se usará la representación en " + (usarGrafo ? "grafo" : "matriz") + ".\n");

        List<Buscador> buscadores = List.of(new BFS(), new BFSHash(), new Dijkstra(), new AStar());
        Resultado[] resultados = new Resultado[buscadores.size()];
        for (int i = 0; i < buscadores.size(); i++) {
            for (int calentamiento = 0; calentamiento < 3; calentamiento++) {
                buscadores.get(i).buscar(laberinto, escenario.inicio(), escenario.fin());
            }
            resultados[i] = buscadores.get(i).buscar(laberinto, escenario.inicio(), escenario.fin());
        }
        imprimirTabla(escenario, resultados);

        int elegido = leerOpcion("¿Qué ruta dibujar? 1) BFS  2) BFS (HashMap)  3) Dijkstra  4) A*  0) ninguna", 0, 4);
        if (elegido > 0) {
            Resultado r = resultados[elegido - 1];
            if (columnas <= ANCHO_MAXIMO_ASCII) {
                salida.println("\n" + r.algoritmo() + "   (S inicio, E fin, * ruta, . celda explorada)");
                salida.println(VisualizadorAscii.dibujar(laberinto, escenario.inicio(), escenario.fin(),
                        new HashSet<>(r.ruta()), new HashSet<>(r.ordenExploracion())));
            } else {
                salida.println("El laberinto es demasiado ancho para la consola; guarda la imagen para verlo.");
            }
        }
        if (confirmar("¿Guardar imágenes PNG en la carpeta 'interactivo'?")) {
            guardarImagenes(escenario, resultados);
        }
    }

    private void imprimirTabla(Escenario escenario, Resultado[] resultados) {
        salida.printf("%-16s | %6s | %5s | %10s | %10s | %s%n", "Algoritmo", "Pasos", "Costo", "Exploradas", "Tiempo ms", "Verificado");
        salida.println("-".repeat(78));
        for (Resultado r : resultados) {
            if (!r.encontrada()) {
                salida.printf("%-16s | sin ruta (explorando %d celdas)%n", r.algoritmo(), r.celdasExploradas());
                continue;
            }
            int verificado = escenario.costoDeRuta(r.ruta());
            salida.printf("%-16s | %6d | %5d | %10d | %10.3f | %s%n", r.algoritmo(), r.longitudRuta() - 1,
                    r.costoTotal(), r.celdasExploradas(), r.tiempoMs(), verificado == r.costoTotal() ? "sí" : "NO COINCIDE");
        }
        salida.println();
    }

    private void guardarImagenes(Escenario escenario, Resultado[] resultados) {
        try {
            Path carpeta = Path.of("interactivo");
            ExportadorImagen.guardarPng(escenario, null, carpeta.resolve("laberinto.png"), 20);
            for (Resultado r : resultados) {
                String nombre = r.algoritmo().replaceAll("[^A-Za-z0-9]+", "_");
                ExportadorImagen.guardarPng(escenario, r.ruta(), carpeta.resolve("ruta_" + nombre + ".png"), 20);
            }
            salida.println("Imágenes guardadas en " + carpeta.toAbsolutePath());
        } catch (IOException e) {
            salida.println("No se pudieron guardar las imágenes: " + e.getMessage());
        }
    }

    private Celda[] elegirPuntos(int[][] matriz, Random random) {
        if (leerOpcion("Inicio y fin: 1) al azar  2) manual", 1, 2) == 1) {
            return SelectorInicioFin.elegirAleatorio(matriz, random);
        }
        while (true) {
            salida.println("Las posiciones empiezan en 0. Las paredes no son válidas.");
            Celda inicio = leerCelda("Inicio");
            Celda fin = leerCelda("Fin");
            try {
                SelectorInicioFin.validar(matriz, inicio, fin);
                return new Celda[]{inicio, fin};
            } catch (IllegalArgumentException e) {
                salida.println("No es válido: " + e.getMessage() + ". Intenta de nuevo.");
            }
        }
    }

    private Celda leerCelda(String nombre) {
        int fila = leerEntero(nombre + " - fila", 1, v -> true);
        int columna = leerEntero(nombre + " - columna", 1, v -> true);
        return new Celda(fila, columna);
    }

    // ---- Lectura con validación (repite la pregunta hasta recibir algo válido) ----

    private interface Validador {
        boolean esValido(int valor);
    }

    private int leerEntero(String pregunta, int porDefecto, Validador validador) {
        while (true) {
            salida.print(pregunta + " [" + porDefecto + "]: ");
            String texto = entrada.nextLine().trim();
            if (texto.isEmpty()) {
                return porDefecto;
            }
            try {
                int valor = Integer.parseInt(texto);
                if (validador.esValido(valor)) {
                    return valor;
                }
                salida.println("  Valor no permitido.");
            } catch (NumberFormatException e) {
                salida.println("  Escribe un número entero.");
            }
        }
    }

    private int leerOpcion(String pregunta, int minimo, int maximo) {
        return leerEntero(pregunta, minimo == 0 ? 0 : 1, v -> v >= minimo && v <= maximo);
    }

    private long leerSemilla() {
        long sugerida = System.nanoTime() % 100000;
        while (true) {
            salida.print("Semilla (Enter = " + sugerida + "): ");
            String texto = entrada.nextLine().trim();
            if (texto.isEmpty()) {
                return sugerida;
            }
            try {
                return Long.parseLong(texto);
            } catch (NumberFormatException e) {
                salida.println("  Escribe un número entero.");
            }
        }
    }

    private boolean confirmar(String pregunta) {
        while (true) {
            salida.print(pregunta + " (s/n) [n]: ");
            String texto = entrada.nextLine().trim().toLowerCase();
            if (texto.isEmpty() || texto.equals("n")) {
                return false;
            }
            if (texto.equals("s")) {
                return true;
            }
            salida.println("  Responde s o n.");
        }
    }
}
