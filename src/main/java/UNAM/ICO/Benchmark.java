package UNAM.ICO;

import UNAM.ICO.busqueda.AStar;
import UNAM.ICO.busqueda.BFS;
import UNAM.ICO.busqueda.BFSHash;
import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.busqueda.Dijkstra;
import UNAM.ICO.generacion.Escenario;
import UNAM.ICO.generacion.GeneradorKruskal;
import UNAM.ICO.generacion.SelectorInicioFin;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.GrafoLaberinto;
import UNAM.ICO.representacion.Laberinto;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Compara los algoritmos y las representaciones sobre laberintos generados con Kruskal.
 * Mide con calentamiento previo y repeticiones, y reporta la mediana de cada laberinto
 * promediada entre laberintos. Escribe dos CSV: por tamaño y por porcentaje de ciclos.
 */
public final class Benchmark {

    private static final int[] TAMANOS = {17, 31, 51, 101, 201, 401};
    private static final int LABERINTOS_POR_TAMANO = 10;
    private static final int[] PORCENTAJES_CICLOS = {0, 5, 10, 20, 40};
    private static final int TAMANO_EXPERIMENTO_CICLOS = 101;
    private static final int LABERINTOS_POR_CICLOS = 20;
    private static final int CALENTAMIENTO = 3;
    private static final int REPETICIONES = 7;

    private Benchmark() {
    }

    private record Combinacion(Buscador buscador, boolean grafo) {
        String nombre() {
            return buscador.nombre() + (grafo ? " [grafo]" : " [matriz]");
        }
    }

    public static void ejecutar(Path carpeta) throws IOException {
        Files.createDirectories(carpeta);
        System.out.println("Benchmark: " + LABERINTOS_POR_TAMANO + " laberintos por tamaño, "
                + CALENTAMIENTO + " corridas de calentamiento y " + REPETICIONES + " mediciones (se usa la mediana).\n");
        porTamano(carpeta);
        porCiclos(carpeta);
        System.out.println("\nCSV guardados en: " + carpeta.toAbsolutePath());
    }

    // ---------------------------------------------------------------- por tamaño

    private static void porTamano(Path carpeta) throws IOException {
        List<Buscador> buscadores = List.of(new BFS(), new BFSHash(), new Dijkstra(), new AStar());
        List<Combinacion> combinaciones = new ArrayList<>();
        for (boolean grafo : new boolean[]{false, true}) {
            for (Buscador b : buscadores) {
                combinaciones.add(new Combinacion(b, grafo));
            }
        }
        StringBuilder csv = new StringBuilder("tamano_matriz,algoritmo,representacion,tiempo_ms,celdas_exploradas,costo_ruta,"
                + "construccion_grafo_ms\n");

        for (int tamano : TAMANOS) {
            double[] tiempo = new double[combinaciones.size()];
            double[] explorados = new double[combinaciones.size()];
            double[] costo = new double[combinaciones.size()];
            double construccionGrafo = 0;
            GeneradorKruskal generador = new GeneradorKruskal(10);

            for (int i = 0; i < LABERINTOS_POR_TAMANO; i++) {
                long semilla = 1000L * tamano + i;
                int[][] matriz = generador.generarEnteros(tamano, tamano, semilla);
                Celda[] puntos = SelectorInicioFin.elegirAleatorio(matriz, new Random(semilla));
                Escenario escenario = new Escenario(matriz, puntos[0], puntos[1]);
                Laberinto enMatriz = escenario.laberinto();
                long t0 = System.nanoTime();
                Laberinto enGrafo = GrafoLaberinto.desde(enMatriz);
                construccionGrafo += (System.nanoTime() - t0) / 1e6;

                Resultado[] resultados = new Resultado[combinaciones.size()];
                for (int k = 0; k < combinaciones.size(); k++) {
                    Combinacion comb = combinaciones.get(k);
                    Laberinto lab = comb.grafo() ? enGrafo : enMatriz;
                    resultados[k] = comb.buscador().buscar(lab, escenario.inicio(), escenario.fin());
                    tiempo[k] += medianaMs(comb.buscador(), lab, escenario);
                    explorados[k] += resultados[k].celdasExploradas();
                    costo[k] += resultados[k].costoTotal();
                    if (escenario.costoDeRuta(resultados[k].ruta()) != resultados[k].costoTotal()) {
                        throw new IllegalStateException("Costo inconsistente en " + comb.nombre());
                    }
                }
                verificarOptimalidad(combinaciones, resultados);
            }

            System.out.println("=== Matriz " + tamano + "x" + tamano + " (promedio de " + LABERINTOS_POR_TAMANO + " laberintos) ===");
            System.out.printf(Locale.ROOT, "%-24s | %12s | %18s | %12s%n", "Algoritmo", "Tiempo ms", "Celdas exploradas", "Costo ruta");
            System.out.println("-".repeat(76));
            for (int k = 0; k < combinaciones.size(); k++) {
                double t = tiempo[k] / LABERINTOS_POR_TAMANO;
                double e = explorados[k] / LABERINTOS_POR_TAMANO;
                double c = costo[k] / LABERINTOS_POR_TAMANO;
                System.out.printf(Locale.ROOT, "%-24s | %12.4f | %18.1f | %12.1f%n", combinaciones.get(k).nombre(), t, e, c);
                csv.append(String.format(Locale.ROOT, "%d,%s,%s,%.5f,%.1f,%.1f,%.4f%n", tamano,
                        combinaciones.get(k).buscador().nombre(), combinaciones.get(k).grafo() ? "grafo" : "matriz",
                        t, e, c, construccionGrafo / LABERINTOS_POR_TAMANO));
            }
            System.out.printf(Locale.ROOT, "Construir el grafo desde la matriz: %.3f ms en promedio%n%n",
                    construccionGrafo / LABERINTOS_POR_TAMANO);
        }
        Files.writeString(carpeta.resolve("benchmark_tamanos.csv"), csv.toString());
    }

    /** Dijkstra y A* deben dar el mismo costo mínimo; ningún algoritmo puede dar un costo menor que ese. */
    private static void verificarOptimalidad(List<Combinacion> combinaciones, Resultado[] resultados) {
        int optimo = -1;
        for (int k = 0; k < combinaciones.size(); k++) {
            if (combinaciones.get(k).buscador() instanceof Dijkstra && !combinaciones.get(k).grafo()) {
                optimo = resultados[k].costoTotal();
            }
        }
        for (int k = 0; k < combinaciones.size(); k++) {
            boolean debeSerOptimo = combinaciones.get(k).buscador() instanceof Dijkstra
                    || combinaciones.get(k).buscador() instanceof AStar;
            if (debeSerOptimo && resultados[k].costoTotal() != optimo) {
                throw new IllegalStateException(combinaciones.get(k).nombre() + " no coincide con el costo óptimo");
            }
            if (resultados[k].costoTotal() < optimo) {
                throw new IllegalStateException(combinaciones.get(k).nombre() + " dio un costo menor al óptimo: imposible");
            }
        }
    }

    // ---------------------------------------------------------------- por porcentaje de ciclos

    private static void porCiclos(Path carpeta) throws IOException {
        Buscador bfs = new BFS();
        Buscador dijkstra = new Dijkstra();
        Buscador aestrella = new AStar();
        StringBuilder csv = new StringBuilder("porcentaje_ciclos,explorados_bfs,explorados_dijkstra,explorados_astar,"
                + "costo_dijkstra,costo_bfs,pct_laberintos_donde_bfs_es_mas_caro,reduccion_astar_vs_dijkstra_pct\n");

        System.out.println("=== Efecto de los ciclos extra (matriz " + TAMANO_EXPERIMENTO_CICLOS + "x" + TAMANO_EXPERIMENTO_CICLOS
                + ", " + LABERINTOS_POR_CICLOS + " laberintos por fila) ===");
        System.out.printf(Locale.ROOT, "%-8s | %9s | %9s | %9s | %10s | %9s | %14s | %12s%n", "Ciclos %", "Expl. BFS",
                "Expl. Dij", "Expl. A*", "Costo Dij", "Costo BFS", "BFS más caro %", "A* ahorra %");
        System.out.println("-".repeat(104));

        for (int porcentaje : PORCENTAJES_CICLOS) {
            GeneradorKruskal generador = new GeneradorKruskal(porcentaje);
            double eb = 0, ed = 0, ea = 0, cd = 0, cb = 0;
            int bfsMasCaro = 0;
            for (int i = 0; i < LABERINTOS_POR_CICLOS; i++) {
                long semilla = 777_000L + i;
                int[][] matriz = generador.generarEnteros(TAMANO_EXPERIMENTO_CICLOS, TAMANO_EXPERIMENTO_CICLOS, semilla);
                Celda[] puntos = SelectorInicioFin.elegirAleatorio(matriz, new Random(semilla));
                Escenario esc = new Escenario(matriz, puntos[0], puntos[1]);
                Laberinto lab = esc.laberinto();
                Resultado rb = bfs.buscar(lab, esc.inicio(), esc.fin());
                Resultado rd = dijkstra.buscar(lab, esc.inicio(), esc.fin());
                Resultado ra = aestrella.buscar(lab, esc.inicio(), esc.fin());
                if (rd.costoTotal() != ra.costoTotal() || rb.costoTotal() < rd.costoTotal()) {
                    throw new IllegalStateException("Costos inconsistentes con " + porcentaje + "% de ciclos, semilla " + semilla);
                }
                eb += rb.celdasExploradas();
                ed += rd.celdasExploradas();
                ea += ra.celdasExploradas();
                cd += rd.costoTotal();
                cb += rb.costoTotal();
                if (rb.costoTotal() > rd.costoTotal()) {
                    bfsMasCaro++;
                }
            }
            int n = LABERINTOS_POR_CICLOS;
            double masCaro = 100.0 * bfsMasCaro / n;
            double ahorro = 100.0 * (ed - ea) / ed;
            System.out.printf(Locale.ROOT, "%-8d | %9.1f | %9.1f | %9.1f | %10.1f | %9.1f | %14.1f | %12.1f%n",
                    porcentaje, eb / n, ed / n, ea / n, cd / n, cb / n, masCaro, ahorro);
            csv.append(String.format(Locale.ROOT, "%d,%.1f,%.1f,%.1f,%.1f,%.1f,%.1f,%.2f%n",
                    porcentaje, eb / n, ed / n, ea / n, cd / n, cb / n, masCaro, ahorro));
        }
        Files.writeString(carpeta.resolve("benchmark_ciclos.csv"), csv.toString());
    }

    // ---------------------------------------------------------------- medición

    /** Calienta y devuelve la mediana del tiempo de búsqueda en milisegundos. */
    private static double medianaMs(Buscador buscador, Laberinto lab, Escenario esc) {
        for (int i = 0; i < CALENTAMIENTO; i++) {
            buscador.buscar(lab, esc.inicio(), esc.fin());
        }
        double[] tiempos = new double[REPETICIONES];
        for (int i = 0; i < REPETICIONES; i++) {
            tiempos[i] = buscador.buscar(lab, esc.inicio(), esc.fin()).tiempoMs();
        }
        Arrays.sort(tiempos);
        return tiempos[REPETICIONES / 2];
    }
}
