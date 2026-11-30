package generacion;

import busqueda.Buscador;
import busqueda.ResultadoBusqueda;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Ejecuta las corridas del proyecto: para cada una genera un laberinto,
 * elige inicio/fin, lo guarda (texto + imagen) y, si hay buscadores,
 * los ejecuta y registra costo, nodos explorados y tiempo.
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

    private final List<ConfiguracionCorrida> corridas;
    private final List<Buscador> buscadores;

    public EjecutorCorridas(List<ConfiguracionCorrida> corridas, List<Buscador> buscadores) {
        this.corridas = corridas;
        this.buscadores = buscadores;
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
        StringBuilder csv = new StringBuilder("corrida,filas_matriz,columnas_matriz,semilla,ciclos_extra,"
                + "inicio,fin,buscador,costo_total,costo_verificado,nodos_explorados,tiempo_ms,longitud_ruta\n");

        for (ConfiguracionCorrida cfg : corridas) {
            String base = String.format("corrida_%02d", cfg.numero());
            Random random = new Random(cfg.semilla());

            long t0 = System.nanoTime();
            GeneradorLaberinto.ResultadoGeneracion gen = new GeneradorLaberinto(
                    cfg.filasLogicas(), cfg.columnasLogicas(), cfg.ciclosExtra(), random).generar();
            Posicion[] puntos = SelectorInicioFin.elegirAleatorio(gen.matriz(), random);
            SelectorInicioFin.validar(gen.matriz(), puntos[0], puntos[1]);
            Laberinto laberinto = new Laberinto(gen.matriz(), puntos[0], puntos[1]);
            double msGeneracion = (System.nanoTime() - t0) / 1e6;

            StringBuilder reporte = new StringBuilder();
            reporte.append("=== Corrida ").append(cfg.numero()).append(" ===\n");
            reporte.append("Celdas lógicas: ").append(cfg.filasLogicas()).append("x").append(cfg.columnasLogicas()).append('\n');
            reporte.append("Matriz: ").append(laberinto.filas()).append("x").append(laberinto.columnas()).append('\n');
            reporte.append("Semilla: ").append(cfg.semilla()).append('\n');
            reporte.append("Aristas totales: ").append(gen.aristasTotales())
                    .append(" | en el árbol (Kruskal): ").append(gen.aristasArbol())
                    .append(" | ciclos extra abiertos: ").append(gen.ciclosAbiertos()).append('\n');
            reporte.append("Inicio: ").append(laberinto.inicio()).append(" | Fin: ").append(laberinto.fin()).append('\n');
            reporte.append(String.format(Locale.ROOT, "Tiempo de generación: %.3f ms%n", msGeneracion));
            reporte.append("\nLaberinto (# pared, 1-9 costo, S inicio, E fin):\n");
            reporte.append(laberinto.toTexto());

            ExportadorImagen.guardarPng(laberinto, null, salida.resolve(base + ".png"), PIXELES_POR_CELDA);

            String prefijoCsv = String.format("%d,%d,%d,%d,%d,%s,%s,", cfg.numero(), laberinto.filas(),
                    laberinto.columnas(), cfg.semilla(), gen.ciclosAbiertos(),
                    laberinto.inicio().toString().replace(",", ";"), laberinto.fin().toString().replace(",", ";"));

            if (buscadores.isEmpty()) {
                csv.append(prefijoCsv).append("-,,,,,\n");
            }
            for (Buscador buscador : buscadores) {
                reporte.append("\n--- ").append(buscador.nombre()).append(" ---\n");
                try {
                    ResultadoBusqueda r = buscador.resolver(laberinto);
                    int verificado = r.ruta().isEmpty() ? -1 : laberinto.costoDeRuta(r.ruta());
                    reporte.append("Costo total: ").append(r.costoTotal()).append('\n');
                    reporte.append("Costo verificado: ").append(verificado);
                    if (verificado != r.costoTotal()) {
                        reporte.append("  <-- ATENCIÓN: no coincide con el costo reportado");
                    }
                    reporte.append('\n');
                    reporte.append("Longitud de la ruta: ").append(r.ruta().size()).append(" celdas\n");
                    reporte.append("Nodos explorados: ").append(r.nodosExplorados()).append('\n');
                    double ms = r.tiempoNanos() / 1e6;
                    reporte.append(String.format(Locale.ROOT, "Tiempo: %.3f ms%n", ms));
                    reporte.append("Ruta: ").append(r.ruta()).append('\n');

                    String nombreArchivo = buscador.nombre().replaceAll("[^A-Za-z0-9]+", "_");
                    ExportadorImagen.guardarPng(laberinto, r.ruta(),
                            salida.resolve(base + "_" + nombreArchivo + ".png"), PIXELES_POR_CELDA);
                    csv.append(prefijoCsv).append(String.format(Locale.ROOT, "%s,%d,%d,%d,%.3f,%d%n",
                            buscador.nombre(), r.costoTotal(), verificado, r.nodosExplorados(), ms, r.ruta().size()));
                } catch (RuntimeException e) {
                    reporte.append("ERROR: ").append(e.getMessage()).append('\n');
                    csv.append(prefijoCsv).append(buscador.nombre()).append(",ERROR,,,,\n");
                }
            }
            Files.writeString(salida.resolve(base + ".txt"), reporte.toString());
            System.out.println("Corrida " + cfg.numero() + " lista (" + laberinto.filas() + "x" + laberinto.columnas() + ")");
        }
        Files.writeString(salida.resolve("resumen.csv"), csv.toString());
    }
}
