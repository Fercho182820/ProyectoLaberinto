package UNAM.ICO.generacion;

import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.GrafoLaberinto;
import UNAM.ICO.representacion.Laberinto;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Ejecuta las corridas del proyecto: para cada una genera un laberinto,
 * elige inicio/fin, lo guarda (texto + imagen) y ejecuta los buscadores registrando
 * costo, celdas exploradas y tiempo. Los buscadores solo conocen la interfaz Laberinto,
 * así que las corridas pueden hacerse con la representación en matriz o en grafo.
 *
 * Salida en la carpeta indicada:
 *   corrida_01.txt / corrida_01.png          laberinto y reporte
 *   corrida_01_<buscador>.png                laberinto con la ruta encontrada
 *   resumen.csv                              una fila por corrida y buscador
 */
public final class EjecutorCorridas {

    public record ConfiguracionCorrida(int numero, int filasLogicas, int columnasLogicas,
                                       int ciclosExtra, long semilla) {
    }

    private static final int PIXELES_POR_CELDA = 24;
    private static final int REPETICIONES_CALENTAMIENTO = 30;
    private static final int REPETICIONES_MEDICION = 7;

    private final List<ConfiguracionCorrida> corridas;
    private final List<Buscador> buscadores;
    private final boolean usarGrafo;

    public EjecutorCorridas(List<ConfiguracionCorrida> corridas, List<Buscador> buscadores) {
        this(corridas, buscadores, false);
    }

    public EjecutorCorridas(List<ConfiguracionCorrida> corridas, List<Buscador> buscadores, boolean usarGrafo) {
        this.corridas = corridas;
        this.buscadores = buscadores;
        this.usarGrafo = usarGrafo;
    }

    /** 15 corridas: 5 pequeñas, 5 medianas y 5 grandes. Ajusta los tamaños a lo que pida el enunciado. */
    public static List<ConfiguracionCorrida> porDefecto(long semillaBase) {
        int[][] grupos = {{8, 8, 3}, {15, 15, 10}, {25, 25, 25}}; // filas, columnas, ciclos extra
        List<ConfiguracionCorrida> lista = new ArrayList<>();
        int numero = 1;
        for (int[] g : grupos) {
            for (int i = 0; i < 5; i++) {
                lista.add(new ConfiguracionCorrida(numero, g[0], g[1], g[2], semillaBase + numero));
                numero++;
            }
        }
        return lista;
    }

    public void ejecutar(Path salida) throws IOException {
        Files.createDirectories(salida);
        String representacion = usarGrafo ? "grafo" : "matriz";
        calentar();
        StringBuilder csv = new StringBuilder("corrida,filas_matriz,columnas_matriz,semilla,ciclos_extra,"
                + "inicio,fin,representacion,buscador,costo_total,costo_verificado,celdas_exploradas,"
                + "tiempo_ms,longitud_ruta\n");

        for (ConfiguracionCorrida cfg : corridas) {
            String base = String.format("corrida_%02d", cfg.numero());
            Random random = new Random(cfg.semilla());

            long t0 = System.nanoTime();
            GeneradorLaberinto.ResultadoGeneracion gen = new GeneradorLaberinto(
                    cfg.filasLogicas(), cfg.columnasLogicas(), cfg.ciclosExtra(), random).generar();
            Celda[] puntos = SelectorInicioFin.elegirAleatorio(gen.matriz(), random);
            SelectorInicioFin.validar(gen.matriz(), puntos[0], puntos[1]);
            Escenario escenario = new Escenario(gen.matriz(), puntos[0], puntos[1]);
            double msGeneracion = (System.nanoTime() - t0) / 1e6;

            Laberinto laberinto = usarGrafo ? GrafoLaberinto.desde(escenario.laberinto()) : escenario.laberinto();

            StringBuilder reporte = new StringBuilder();
            reporte.append("=== Corrida ").append(cfg.numero()).append(" ===\n");
            reporte.append("Celdas lógicas: ").append(cfg.filasLogicas()).append("x").append(cfg.columnasLogicas()).append('\n');
            reporte.append("Matriz: ").append(escenario.filas()).append("x").append(escenario.columnas()).append('\n');
            reporte.append("Semilla: ").append(cfg.semilla()).append('\n');
            reporte.append("Representación: ").append(representacion).append('\n');
            reporte.append("Aristas totales: ").append(gen.aristasTotales())
                    .append(" | en el árbol (Kruskal): ").append(gen.aristasArbol())
                    .append(" | ciclos extra abiertos: ").append(gen.ciclosAbiertos()).append('\n');
            reporte.append("Inicio: ").append(escenario.inicio()).append(" | Fin: ").append(escenario.fin()).append('\n');
            reporte.append(String.format(Locale.ROOT, "Tiempo de generación: %.3f ms%n", msGeneracion));
            reporte.append("\nLaberinto (# pared, 1-9 costo, S inicio, E fin):\n");
            reporte.append(escenario.toTexto());

            ExportadorImagen.guardarPng(escenario, null, salida.resolve(base + ".png"), PIXELES_POR_CELDA);

            String prefijoCsv = String.format("%d,%d,%d,%d,%d,%s,%s,%s,", cfg.numero(), escenario.filas(),
                    escenario.columnas(), cfg.semilla(), gen.ciclosAbiertos(),
                    escenario.inicio().toString().replace(",", ";"), escenario.fin().toString().replace(",", ";"),
                    representacion);

            if (buscadores.isEmpty()) {
                csv.append(prefijoCsv).append("-,,,,,\n");
            }
            for (Buscador buscador : buscadores) {
                reporte.append("\n--- ").append(buscador.nombre()).append(" ---\n");
                try {
                    Resultado r = buscador.buscar(laberinto, escenario.inicio(), escenario.fin());
                    int verificado = r.ruta().isEmpty() ? -1 : escenario.costoDeRuta(r.ruta());
                    reporte.append("Costo total: ").append(r.costoTotal()).append('\n');
                    reporte.append("Costo verificado: ").append(verificado);
                    if (verificado != r.costoTotal()) {
                        reporte.append("  <-- ATENCIÓN: no coincide con el costo reportado");
                    }
                    reporte.append('\n');
                    reporte.append("Longitud de la ruta: ").append(r.ruta().size()).append(" celdas\n");
                    reporte.append("Celdas exploradas: ").append(r.celdasExploradas()).append('\n');
                    double ms = medianaMs(buscador, laberinto, escenario);
                    reporte.append(String.format(Locale.ROOT, "Tiempo (mediana de %d ejecuciones): %.3f ms%n", REPETICIONES_MEDICION, ms));
                    reporte.append("Ruta: ").append(r.ruta()).append('\n');

                    String nombreArchivo = buscador.nombre().replaceAll("[^A-Za-z0-9]+", "_");
                    ExportadorImagen.guardarPng(escenario, r.ruta(),
                            salida.resolve(base + "_" + nombreArchivo + ".png"), PIXELES_POR_CELDA);
                    csv.append(prefijoCsv).append(String.format(Locale.ROOT, "%s,%d,%d,%d,%.3f,%d%n",
                            buscador.nombre(), r.costoTotal(), verificado, r.celdasExploradas(), ms, r.ruta().size()));
                } catch (RuntimeException e) {
                    reporte.append("ERROR: ").append(e.getMessage()).append('\n');
                    csv.append(prefijoCsv).append(buscador.nombre()).append(",ERROR,,,,\n");
                }
            }
            Files.writeString(salida.resolve(base + ".txt"), reporte.toString());
            System.out.println("Corrida " + cfg.numero() + " lista (" + escenario.filas() + "x" + escenario.columnas() + ")");
        }
        Files.writeString(salida.resolve("resumen.csv"), csv.toString());
    }

    /**
     * Ejecuta cada buscador varias veces sobre un laberinto de prueba antes de las corridas reales.
     * Sin esto, la primera medición incluye el calentamiento de la JVM y sale mucho más lenta.
     */
    private void calentar() {
        if (buscadores.isEmpty()) {
            return;
        }
        Random random = new Random(1L);
        int[][] matriz = new GeneradorLaberinto(15, 15, 10, random).generar().matriz();
        Celda[] puntos = SelectorInicioFin.elegirAleatorio(matriz, random);
        Escenario escenario = new Escenario(matriz, puntos[0], puntos[1]);
        Laberinto laberinto = usarGrafo ? GrafoLaberinto.desde(escenario.laberinto()) : escenario.laberinto();
        for (int i = 0; i < REPETICIONES_CALENTAMIENTO; i++) {
            for (Buscador buscador : buscadores) {
                buscador.buscar(laberinto, escenario.inicio(), escenario.fin());
            }
        }
    }

    /** Tiempo de búsqueda como mediana de varias ejecuciones, para no depender de una sola medición. */
    private double medianaMs(Buscador buscador, Laberinto laberinto, Escenario escenario) {
        double[] tiempos = new double[REPETICIONES_MEDICION];
        for (int i = 0; i < tiempos.length; i++) {
            tiempos[i] = buscador.buscar(laberinto, escenario.inicio(), escenario.fin()).tiempoMs();
        }
        java.util.Arrays.sort(tiempos);
        return tiempos[tiempos.length / 2];
    }
}
