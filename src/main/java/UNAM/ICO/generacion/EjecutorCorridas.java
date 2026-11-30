package UNAM.ICO.generacion;

import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.MatrizLaberinto;
import UNAM.ICO.vista.VisualizadorAscii;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Ejecuta las corridas del proyecto: para cada una genera un laberinto,
 * elige inicio/fin, lo guarda (texto + imagen) y, si hay buscadores,
 * los ejecuta y registra costo, celdas exploradas y tiempo.
 *
 * Salida en la carpeta indicada:
 *   corrida_01.txt / corrida_01.png          laberinto y reporte
 *   corrida_01_<buscador>.png                laberinto con la ruta y lo explorado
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

    /** 15 corridas: 5 pequeñas (17x17), 5 medianas (31x31) y 5 grandes (51x51). */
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
                + "inicio,fin,buscador,costo_total,costo_verificado,celdas_exploradas,tiempo_ms,longitud_ruta\n");

        for (ConfiguracionCorrida cfg : corridas) {
            String base = String.format("corrida_%02d", cfg.numero());
            Random random = new Random(cfg.semilla());

            long t0 = System.nanoTime();
            GeneradorLaberinto.ResultadoGeneracion gen = new GeneradorLaberinto(
                    cfg.filasLogicas(), cfg.columnasLogicas(), cfg.ciclosExtra(), random).generar();
            MatrizLaberinto lab = gen.laberinto();
            Celda[] puntos = SelectorInicioFin.elegirAleatorio(lab, random);
            Celda inicio = puntos[0];
            Celda fin = puntos[1];
            SelectorInicioFin.validar(lab, inicio, fin);
            double msGeneracion = (System.nanoTime() - t0) / 1e6;

            StringBuilder reporte = new StringBuilder();
            reporte.append("=== Corrida ").append(cfg.numero()).append(" ===\n");
            reporte.append("Celdas lógicas: ").append(cfg.filasLogicas()).append("x").append(cfg.columnasLogicas()).append('\n');
            reporte.append("Matriz: ").append(lab.filas()).append("x").append(lab.columnas()).append('\n');
            reporte.append("Semilla: ").append(cfg.semilla()).append('\n');
            reporte.append("Aristas totales: ").append(gen.aristasTotales())
                    .append(" | en el árbol (Kruskal): ").append(gen.aristasArbol())
                    .append(" | ciclos extra abiertos: ").append(gen.ciclosAbiertos()).append('\n');
            reporte.append("Inicio: ").append(texto(inicio)).append(" | Fin: ").append(texto(fin)).append('\n');
            reporte.append(String.format(Locale.ROOT, "Tiempo de generación: %.3f ms%n", msGeneracion));
            reporte.append("\nLaberinto (## pared, 1-9 costo de entrar a la celda, S inicio, E fin):\n");
            reporte.append(VisualizadorAscii.dibujar(lab, inicio, fin, Set.of(), Set.of()));

            ExportadorImagen.guardarPng(lab, inicio, fin, null, null, salida.resolve(base + ".png"), PIXELES_POR_CELDA);

            String prefijoCsv = String.format("%d,%d,%d,%d,%d,%s,%s,", cfg.numero(), lab.filas(),
                    lab.columnas(), cfg.semilla(), gen.ciclosAbiertos(),
                    texto(inicio).replace(",", ";"), texto(fin).replace(",", ";"));

            if (buscadores.isEmpty()) {
                csv.append(prefijoCsv).append("-,,,,,\n");
            }
            for (Buscador buscador : buscadores) {
                reporte.append("\n--- ").append(buscador.nombre()).append(" ---\n");
                try {
                    Resultado r = buscador.buscar(lab, inicio, fin);
                    if (!r.encontrada()) {
                        reporte.append("ATENCIÓN: no encontró ruta, pero el laberinto es conexo.\n");
                        csv.append(prefijoCsv).append(buscador.nombre()).append(",SIN_RUTA,,,,\n");
                        continue;
                    }
                    int verificado = VerificadorRuta.costo(lab, r.ruta(), inicio, fin);
                    reporte.append("Costo total: ").append(r.costoTotal()).append('\n');
                    reporte.append("Costo verificado: ").append(verificado);
                    if (verificado != r.costoTotal()) {
                        reporte.append("  <-- ATENCIÓN: no coincide con el costo reportado");
                    }
                    reporte.append('\n');
                    reporte.append("Longitud de la ruta: ").append(r.longitudRuta()).append(" celdas\n");
                    reporte.append("Celdas exploradas: ").append(r.celdasExploradas()).append('\n');
                    reporte.append(String.format(Locale.ROOT, "Tiempo: %.3f ms%n", r.tiempoMs()));
                    reporte.append("Laberinto con la ruta (*) y lo explorado (.):\n");
                    reporte.append(VisualizadorAscii.dibujar(lab, inicio, fin,
                            new HashSet<>(r.ruta()), new HashSet<>(r.ordenExploracion())));
                    reporte.append("Ruta: ").append(r.ruta()).append('\n');

                    String nombreArchivo = buscador.nombre().replaceAll("[^A-Za-z0-9]+", "_");
                    ExportadorImagen.guardarPng(lab, inicio, fin, r.ruta(), r.ordenExploracion(),
                            salida.resolve(base + "_" + nombreArchivo + ".png"), PIXELES_POR_CELDA);
                    csv.append(prefijoCsv).append(String.format(Locale.ROOT, "%s,%d,%d,%d,%.3f,%d%n",
                            buscador.nombre(), r.costoTotal(), verificado, r.celdasExploradas(),
                            r.tiempoMs(), r.longitudRuta()));
                } catch (RuntimeException e) {
                    reporte.append("ERROR: ").append(e.getMessage()).append('\n');
                    csv.append(prefijoCsv).append(buscador.nombre()).append(",ERROR,,,,\n");
                }
            }
            Files.writeString(salida.resolve(base + ".txt"), reporte.toString());
            System.out.println("Corrida " + cfg.numero() + " lista (" + lab.filas() + "x" + lab.columnas() + ")");
        }
        Files.writeString(salida.resolve("resumen.csv"), csv.toString());
    }

    private static String texto(Celda c) {
        return "(" + c.fila() + "," + c.col() + ")";
    }
}
