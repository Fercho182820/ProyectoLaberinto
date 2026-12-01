package UNAM.ICO;

import UNAM.ICO.busqueda.AStar;
import UNAM.ICO.busqueda.BFS;
import UNAM.ICO.busqueda.BFSHash;
import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.busqueda.Dijkstra;
import UNAM.ICO.generacion.EjecutorCorridas;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Punto de entrada.
 *   (sin argumentos)                            modo interactivo en consola
 *   evidencias [carpeta] [semilla] [matriz|grafo]   las 15 corridas con sus reportes e imágenes
 *   benchmark [carpeta]                         comparación de tiempos y celdas exploradas
 */
public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length == 0 || args[0].equals("interactivo")) {
            new ModoInteractivo(System.in, System.out).ejecutar();
            return;
        }
        switch (args[0]) {
            case "evidencias" -> evidencias(args);
            case "benchmark" -> Benchmark.ejecutar(Path.of(args.length > 1 ? args[1] : "benchmark"));
            default -> System.out.println("Uso: java UNAM.ICO.Main [interactivo | evidencias [carpeta] [semilla] [matriz|grafo] | benchmark [carpeta]]");
        }
    }

    private static void evidencias(String[] args) throws IOException {
        Path salida = Path.of(args.length > 1 ? args[1] : "evidencias");
        long semillaBase = args.length > 2 ? Long.parseLong(args[2]) : 2026L;
        boolean usarGrafo = args.length > 3 && args[3].equalsIgnoreCase("grafo");

        List<Buscador> buscadores = List.of(new BFS(), new BFSHash(), new Dijkstra(), new AStar());
        new EjecutorCorridas(EjecutorCorridas.porDefecto(semillaBase), buscadores, usarGrafo).ejecutar(salida);
        System.out.println("Evidencias guardadas en: " + salida.toAbsolutePath());
    }
}
