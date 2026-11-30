package UNAM.ICO.generacion;

import UNAM.ICO.representacion.MatrizLaberinto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Genera laberintos con el algoritmo de Kruskal.
 *
 * Se trabaja sobre una rejilla de R x C celdas "lógicas". Cada par de celdas
 * vecinas es una arista con un peso aleatorio. Kruskal recorre las aristas de
 * menor a mayor peso y abre la pared entre dos celdas solo si pertenecen a
 * conjuntos distintos (Union-Find); el resultado es un árbol de expansión
 * (laberinto perfecto: un único camino entre cualquier par de celdas), por lo
 * que el laberinto siempre es conexo y por tanto siempre tiene solución.
 *
 * Después se abren algunas paredes extra para crear ciclos (caminos
 * alternativos), que es lo que hace interesante comparar BFS y Dijkstra.
 *
 * La matriz resultante mide (2R+1) x (2C+1): las celdas lógicas quedan en las
 * posiciones impares y las paredes entre ellas en las posiciones intermedias.
 * Cada celda transitable recibe un costo aleatorio entre 1 y 9
 * ({@link MatrizLaberinto#MAX_COSTO}).
 */
public final class GeneradorLaberinto {

    public static final int COSTO_MIN = 1;
    public static final int COSTO_MAX = MatrizLaberinto.MAX_COSTO;

    /** Resultado de una generación, con estadísticas útiles para el reporte. */
    public record ResultadoGeneracion(MatrizLaberinto laberinto, int ciclosAbiertos,
                                      int aristasTotales, int aristasArbol) {
    }

    private record Arista(int a, int b, double peso) {
    }

    private final int filasLogicas;
    private final int columnasLogicas;
    private final int ciclosExtra;
    private final Random random;

    public GeneradorLaberinto(int filasLogicas, int columnasLogicas, int ciclosExtra, Random random) {
        if (filasLogicas < 1 || columnasLogicas < 1) {
            throw new IllegalArgumentException("El laberinto necesita al menos 1x1 celdas lógicas");
        }
        if (ciclosExtra < 0) {
            throw new IllegalArgumentException("ciclosExtra no puede ser negativo");
        }
        this.filasLogicas = filasLogicas;
        this.columnasLogicas = columnasLogicas;
        this.ciclosExtra = ciclosExtra;
        this.random = random;
    }

    public ResultadoGeneracion generar() {
        // MatrizLaberinto nace con todo en pared; solo hay que "abrir" lo transitable.
        MatrizLaberinto lab = new MatrizLaberinto(2 * filasLogicas + 1, 2 * columnasLogicas + 1);

        // 1. Todas las celdas lógicas son transitables con costo aleatorio.
        for (int r = 0; r < filasLogicas; r++) {
            for (int c = 0; c < columnasLogicas; c++) {
                lab.abrir(2 * r + 1, 2 * c + 1, costoAleatorio());
            }
        }

        // 2. Aristas entre celdas vecinas, con peso aleatorio.
        List<Arista> aristas = new ArrayList<>();
        for (int r = 0; r < filasLogicas; r++) {
            for (int c = 0; c < columnasLogicas; c++) {
                int id = r * columnasLogicas + c;
                if (c + 1 < columnasLogicas) {
                    aristas.add(new Arista(id, id + 1, random.nextDouble()));
                }
                if (r + 1 < filasLogicas) {
                    aristas.add(new Arista(id, id + columnasLogicas, random.nextDouble()));
                }
            }
        }
        aristas.sort((x, y) -> Double.compare(x.peso(), y.peso()));

        // 3. Kruskal: abre la pared solo si no forma ciclo.
        UnionFind uf = new UnionFind(filasLogicas * columnasLogicas);
        List<Arista> descartadas = new ArrayList<>();
        int aristasArbol = 0;
        for (Arista arista : aristas) {
            if (uf.unir(arista.a(), arista.b())) {
                abrirPared(lab, arista);
                aristasArbol++;
            } else {
                descartadas.add(arista);
            }
        }

        // 4. Ciclos extra: abre algunas de las paredes que Kruskal descartó.
        Collections.shuffle(descartadas, random);
        int ciclos = Math.min(ciclosExtra, descartadas.size());
        for (int i = 0; i < ciclos; i++) {
            abrirPared(lab, descartadas.get(i));
        }

        return new ResultadoGeneracion(lab, ciclos, aristas.size(), aristasArbol);
    }

    private void abrirPared(MatrizLaberinto lab, Arista arista) {
        int ra = arista.a() / columnasLogicas;
        int ca = arista.a() % columnasLogicas;
        int rb = arista.b() / columnasLogicas;
        int cb = arista.b() % columnasLogicas;
        // Las celdas están en (2r+1, 2c+1); la pared entre ellas queda en el punto medio.
        lab.abrir(ra + rb + 1, ca + cb + 1, costoAleatorio());
    }

    private int costoAleatorio() {
        return COSTO_MIN + random.nextInt(COSTO_MAX - COSTO_MIN + 1);
    }
}
