package UNAM.ICO.generacion;

import UNAM.ICO.busqueda.BFS;
import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.busqueda.Dijkstra;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.MatrizLaberinto;
import UNAM.ICO.vista.VisualizadorAscii;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

/**
 * Punto de entrada de la parte de generación (no toca el Main compartido).
 *
 * <pre>
 *   java -cp out UNAM.ICO.generacion.MainGeneracion                              menú
 *   java -cp out UNAM.ICO.generacion.MainGeneracion interactivo                  un laberinto, con todo en consola
 *   java -cp out UNAM.ICO.generacion.MainGeneracion corridas [carpeta] [semilla] las 15 corridas (evidencias/, 2026)
 * </pre>
 */
public final class MainGeneracion {

    private static final int TAMANO_MINIMO = 15;

    private MainGeneracion() {
    }

    /** Algoritmos que se ejecutan sobre cada laberinto. Aquí se agrega A* cuando esté listo. */
    private static List<Buscador> buscadores() {
        return List.of(new BFS(), new Dijkstra());
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equalsIgnoreCase("interactivo")) {
            interactivo(new Scanner(System.in));
        } else if (args.length > 0 && args[0].equalsIgnoreCase("corridas")) {
            corridas(args.length > 1 ? args[1] : null, args.length > 2 ? args[2] : null);
        } else {
            Scanner in = new Scanner(System.in);
            System.out.println("1) Modo interactivo (un laberinto)");
            System.out.println("2) Ejecutar las 15 corridas de evidencia");
            if (pedir(in, "Opción [1]: ", "1").equals("2")) {
                corridas(null, null);
            } else {
                interactivo(in);
            }
        }
    }

    private static void corridas(String carpeta, String semilla) throws IOException {
        Path salida = Path.of(carpeta != null ? carpeta : "evidencias");
        long semillaBase = semilla != null ? Long.parseLong(semilla) : 2026L;
        new EjecutorCorridas(EjecutorCorridas.porDefecto(semillaBase), buscadores()).ejecutar(salida);
        System.out.println("Evidencias guardadas en: " + salida.toAbsolutePath());
    }

    private static void interactivo(Scanner in) throws IOException {
        System.out.println("=== Generador de laberintos ===");
        int filas = pedirEntero(in, "Filas (mínimo " + TAMANO_MINIMO + ") [21]: ", 21, TAMANO_MINIMO, 201);
        int columnas = pedirEntero(in, "Columnas (mínimo " + TAMANO_MINIMO + ") [21]: ", 21, TAMANO_MINIMO, 201);
        // La matriz siempre mide (2R+1) x (2C+1): si el tamaño pedido es par se sube al siguiente impar.
        int filasLogicas = filas / 2;
        int columnasLogicas = columnas / 2;
        int filasMatriz = 2 * filasLogicas + 1;
        int columnasMatriz = 2 * columnasLogicas + 1;
        if (filasMatriz != filas || columnasMatriz != columnas) {
            System.out.println("Nota: el laberinto mide " + filasMatriz + "x" + columnasMatriz
                    + " (las dimensiones deben ser impares).");
        }
        int ciclosPorDefecto = Math.max(3, filasLogicas * columnasLogicas / 20);
        int ciclos = pedirEntero(in, "Ciclos extra (caminos alternativos) [" + ciclosPorDefecto + "]: ",
                ciclosPorDefecto, 0, 100000);
        long semilla = Long.parseLong(pedir(in, "Semilla [aleatoria]: ", String.valueOf(System.nanoTime())));
        Random random = new Random(semilla);

        MatrizLaberinto lab = new GeneradorLaberinto(filasLogicas, columnasLogicas, ciclos, random)
                .generar().laberinto();

        Celda[] puntos;
        String modo = pedir(in, "Inicio y fin: (a)leatorio o (m)anual [a]: ", "a").toLowerCase(Locale.ROOT);
        if (modo.startsWith("m")) {
            puntos = pedirPuntosManuales(in, lab);
        } else {
            puntos = SelectorInicioFin.elegirAleatorio(lab, random);
        }
        Celda inicio = puntos[0];
        Celda fin = puntos[1];

        System.out.println();
        System.out.println("Semilla: " + semilla + " | Inicio: " + texto(inicio) + " | Fin: " + texto(fin));
        System.out.println("(## pared, 1-9 costo de entrar a la celda, S inicio, E fin)");
        System.out.println(VisualizadorAscii.dibujar(lab, inicio, fin, Set.of(), Set.of()));

        Resultado ultimo = null;
        for (Buscador buscador : buscadores()) {
            Resultado r = buscador.buscar(lab, inicio, fin);
            System.out.println("--- " + r.algoritmo() + " ---");
            if (!r.encontrada()) {
                System.out.println("Sin solución.");
                continue;
            }
            System.out.println("Costo total: " + r.costoTotal()
                    + " (verificado: " + VerificadorRuta.costo(lab, r.ruta(), inicio, fin) + ")");
            System.out.println("Longitud de la ruta: " + r.longitudRuta() + " celdas");
            System.out.println("Celdas exploradas: " + r.celdasExploradas());
            System.out.println(String.format(Locale.ROOT, "Tiempo: %.3f ms", r.tiempoMs()));
            System.out.println("(* = ruta)");
            System.out.println(VisualizadorAscii.dibujar(lab, inicio, fin, new HashSet<>(r.ruta()), Set.of()));
            ultimo = r;
        }

        String guardar = pedir(in, "¿Guardar imagen PNG con la última ruta? (s/n) [n]: ", "n").toLowerCase(Locale.ROOT);
        if (guardar.startsWith("s")) {
            Path png = Path.of("laberinto_interactivo.png");
            ExportadorImagen.guardarPng(lab, inicio, fin, ultimo == null ? null : ultimo.ruta(),
                    ultimo == null ? null : ultimo.ordenExploracion(), png, 24);
            System.out.println("Imagen guardada en: " + png.toAbsolutePath());
        }
    }

    /** Pide inicio y fin como "fila columna" (desde 0) hasta que sean válidos y alcanzables. */
    private static Celda[] pedirPuntosManuales(Scanner in, MatrizLaberinto lab) {
        System.out.println("Coordenadas como \"fila columna\" desde 0 (0.." + (lab.filas() - 1)
                + " y 0.." + (lab.columnas() - 1) + "). Deben ser celdas libres (no ##).");
        while (true) {
            Celda inicio = pedirCelda(in, "Inicio: ");
            Celda fin = pedirCelda(in, "Fin: ");
            try {
                SelectorInicioFin.validar(lab, inicio, fin);
                return new Celda[]{inicio, fin};
            } catch (IllegalArgumentException e) {
                System.out.println("Inválido: " + e.getMessage() + ". Intenta de nuevo.");
            }
        }
    }

    private static Celda pedirCelda(Scanner in, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String[] partes = leer(in).replace(",", " ").trim().split("\\s+");
            try {
                if (partes.length == 2) {
                    return new Celda(Integer.parseInt(partes[0]), Integer.parseInt(partes[1]));
                }
            } catch (NumberFormatException ignorado) {
                // cae al mensaje de abajo
            }
            System.out.println("Escribe dos números, por ejemplo: 1 1");
        }
    }

    private static int pedirEntero(Scanner in, String mensaje, int porDefecto, int min, int max) {
        while (true) {
            String texto = pedir(in, mensaje, String.valueOf(porDefecto));
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException ignorado) {
                // cae al mensaje de abajo
            }
            System.out.println("Escribe un entero entre " + min + " y " + max + ".");
        }
    }

    private static String pedir(Scanner in, String mensaje, String porDefecto) {
        System.out.print(mensaje);
        String texto = leer(in).trim();
        return texto.isEmpty() ? porDefecto : texto;
    }

    private static String leer(Scanner in) {
        if (!in.hasNextLine()) {
            throw new IllegalStateException("Entrada terminada");
        }
        return in.nextLine();
    }

    private static String texto(Celda c) {
        return "(" + c.fila() + "," + c.col() + ")";
    }
}
