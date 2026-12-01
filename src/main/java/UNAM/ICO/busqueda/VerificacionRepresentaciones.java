package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.GrafoLaberinto;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Comprueba que MatrizLaberinto y GrafoLaberinto son intercambiables: misma estructura y
 * resultados idénticos (ruta, costo y orden de exploración) con los cuatro buscadores.
 */
public class VerificacionRepresentaciones {

    private static int pasan = 0;
    private static int fallan = 0;

    public static void main(String[] args) {
        System.out.println("--- Equivalencia en 300 laberintos aleatorios ---");
        Random rnd = new Random(7);
        Buscador[] buscadores = {new BFS(), new BFSHash(), new Dijkstra(), new AStar()};
        int comparaciones = 0;
        int fallosEquivalencia = 0;

        for (int i = 0; i < 300; i++) {
            MatrizLaberinto m = aleatorio(rnd, 5 + rnd.nextInt(16), 5 + rnd.nextInt(16), 0.30);
            List<Celda> libres = celdasLibres(m);
            if (libres.isEmpty()) {
                i--;
                continue;
            }
            GrafoLaberinto g = GrafoLaberinto.desde(m);

            boolean ok = g.filas() == m.filas() && g.columnas() == m.columnas();
            ok &= g.cantidadNodos() == libres.size();
            ok &= g.cantidadAristas() == contarAristas(m);
            for (int f = -1; f <= m.filas(); f++) {                       // incluye celdas fuera de rango
                for (int c = -1; c <= m.columnas(); c++) {
                    ok &= g.esTransitable(f, c) == m.esTransitable(f, c);
                }
            }
            for (Celda celda : libres) {
                ok &= g.costo(celda.fila(), celda.col()) == m.costo(celda.fila(), celda.col());
                ok &= g.vecinos(celda).equals(m.vecinos(celda));          // mismos vecinos, mismo orden
            }

            Celda inicio = libres.get(rnd.nextInt(libres.size()));
            Celda fin = libres.get(rnd.nextInt(libres.size()));
            for (Buscador b : buscadores) {
                Resultado rm = b.buscar(m, inicio, fin);
                Resultado rg = b.buscar(g, inicio, fin);
                ok &= rm.encontrada() == rg.encontrada()
                        && rm.ruta().equals(rg.ruta())
                        && rm.costoTotal() == rg.costoTotal()
                        && rm.ordenExploracion().equals(rg.ordenExploracion());
                comparaciones++;
            }
            if (!ok) {
                fallosEquivalencia++;
                System.out.println("  FALLA en el laberinto " + i);
            }
        }
        espera("300 laberintos: estructura idéntica y " + comparaciones + " búsquedas con resultados idénticos",
                fallosEquivalencia == 0);

        System.out.println("--- Casos concretos del grafo ---");
        GrafoLaberinto costos = GrafoLaberinto.desdeTexto("#######", "#11911#", "#1###1#", "#11111#", "#######");
        espera("laberinto de costos: 12 nodos y 12 aristas (un árbol tendría 11: la arista extra es el ciclo)",
                costos.cantidadNodos() == 12 && costos.cantidadAristas() == 12);
        GrafoLaberinto pasillo = GrafoLaberinto.desdeTexto("######", "#1111#", "######");
        espera("pasillo recto: 4 nodos y 3 aristas (V - 1, es un árbol)",
                pasillo.cantidadNodos() == 4 && pasillo.cantidadAristas() == 3);
        GrafoLaberinto unico = GrafoLaberinto.desdeTexto("###", "#1#", "###");
        espera("una sola celda libre: 1 nodo y 0 aristas", unico.cantidadNodos() == 1 && unico.cantidadAristas() == 0);
        GrafoLaberinto vacio = GrafoLaberinto.desdeTexto("###", "###", "###");
        espera("todo pared: 0 nodos y 0 aristas", vacio.cantidadNodos() == 0 && vacio.cantidadAristas() == 0);

        System.out.println("--- Ataques al grafo ---");
        lanza("desde(null)", NullPointerException.class, () -> GrafoLaberinto.desde(null));
        lanza("desdeTexto sin filas", IllegalArgumentException.class, () -> GrafoLaberinto.desdeTexto());
        lanza("costo() de una pared", IllegalArgumentException.class, () -> costos.costo(0, 0));
        lanza("costo() fuera de rango", IllegalArgumentException.class, () -> costos.costo(-4, 99));
        lanza("vecinos(null)", NullPointerException.class, () -> costos.vecinos(null));
        espera("vecinos de una pared devuelve lista vacía", costos.vecinos(new Celda(0, 0)).isEmpty());
        lanza("la lista de vecinos no se puede modificar", UnsupportedOperationException.class,
                () -> costos.vecinos(new Celda(1, 1)).add(new Celda(9, 9)));
        lanza("buscar con inicio en pared sobre el grafo", IllegalArgumentException.class,
                () -> new Dijkstra().buscar(costos, new Celda(0, 0), new Celda(1, 5)));
        lanza("buscar en un grafo vacío", IllegalArgumentException.class,
                () -> new BFS().buscar(vacio, new Celda(1, 1), new Celda(1, 1)));

        System.out.println();
        System.out.println("RESUMEN: " + pasan + " pasan, " + fallan + " fallan");
    }

    /** Cuenta aristas de forma independiente al grafo: pares de celdas libres contiguas (derecha y abajo). */
    private static long contarAristas(Laberinto lab) {
        long aristas = 0;
        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                if (lab.esTransitable(f, c)) {
                    if (lab.esTransitable(f, c + 1)) aristas++;
                    if (lab.esTransitable(f + 1, c)) aristas++;
                }
            }
        }
        return aristas;
    }

    private static MatrizLaberinto aleatorio(Random rnd, int filas, int cols, double probPared) {
        MatrizLaberinto lab = new MatrizLaberinto(filas, cols);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                if (rnd.nextDouble() >= probPared) {
                    lab.abrir(f, c, 1 + rnd.nextInt(MatrizLaberinto.MAX_COSTO));
                }
            }
        }
        return lab;
    }

    private static List<Celda> celdasLibres(Laberinto lab) {
        List<Celda> libres = new ArrayList<>();
        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                if (lab.esTransitable(f, c)) {
                    libres.add(new Celda(f, c));
                }
            }
        }
        return libres;
    }

    private static void lanza(String caso, Class<? extends Throwable> esperada, Runnable accion) {
        try {
            accion.run();
            falla(caso, "no lanzó " + esperada.getSimpleName());
        } catch (Throwable t) {
            if (esperada.isInstance(t)) {
                pasa(caso);
            } else {
                falla(caso, "lanzó " + t.getClass().getSimpleName() + ": " + t.getMessage());
            }
        }
    }

    private static void espera(String caso, boolean condicion) {
        if (condicion) pasa(caso); else falla(caso, "la condición no se cumplió");
    }

    private static void pasa(String caso) {
        pasan++;
        System.out.println("  PASA  " + caso);
    }

    private static void falla(String caso, String motivo) {
        fallan++;
        System.out.println("  FALLA " + caso + "  ->  " + motivo);
    }
}
