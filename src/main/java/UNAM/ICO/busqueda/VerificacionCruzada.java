package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Verificación cruzada de BFS, Dijkstra y A* contra un método ingenuo e independiente
 * (relajación repetida hasta que nada mejora) en cientos de laberintos aleatorios.
 */
public class VerificacionCruzada {

    private static final int INF = Integer.MAX_VALUE;

    public static void main(String[] args) {
        int casos = 500;
        Random rnd = new Random(2026);          // semilla fija: la prueba es reproducible
        Buscador bfs = new BFS();
        Buscador dijkstra = new Dijkstra();
        Buscador aestrella = new AStar();
        Buscador aestrellaCero = new AStar(new HeuristicaCero());
        Heuristica heuristica = new HeuristicaEuclidiana();

        int conRuta = 0, sinRuta = 0, bfsMasCaro = 0, aMenosQueD = 0, fallos = 0;
        long sumaBfs = 0, sumaDijkstra = 0, sumaAStar = 0;

        for (int i = 0; i < casos; i++) {
            int filas = 5 + rnd.nextInt(16);
            int cols = 5 + rnd.nextInt(16);
            MatrizLaberinto lab = aleatorio(rnd, filas, cols, 0.30);
            List<Celda> libres = celdasLibres(lab);
            if (libres.isEmpty()) {
                i--;
                continue;
            }
            Celda inicio = libres.get(rnd.nextInt(libres.size()));
            Celda fin = libres.get(rnd.nextInt(libres.size()));

            int esperado = costoReferencia(lab, inicio, fin);   // -1 si no hay ruta
            Resultado b = bfs.buscar(lab, inicio, fin);
            Resultado d = dijkstra.buscar(lab, inicio, fin);
            Resultado a = aestrella.buscar(lab, inicio, fin);
            Resultado a0 = aestrellaCero.buscar(lab, inicio, fin);

            boolean hay = esperado >= 0;
            boolean ok = b.encontrada() == hay && d.encontrada() == hay
                    && a.encontrada() == hay && a0.encontrada() == hay;
            if (hay) {
                conRuta++;
                ok &= d.costoTotal() == esperado && a.costoTotal() == esperado && a0.costoTotal() == esperado;
                ok &= rutaValida(lab, d.ruta(), inicio, fin) && rutaValida(lab, a.ruta(), inicio, fin);
                ok &= Rutas.costo(lab, d.ruta()) == d.costoTotal() && Rutas.costo(lab, a.ruta()) == a.costoTotal();
                ok &= b.costoTotal() >= d.costoTotal();                          // BFS nunca es más barato
                ok &= b.longitudRuta() <= d.longitudRuta();                      // BFS nunca usa más pasos
                ok &= a.celdasExploradas() <= d.celdasExploradas();              // A* nunca explora más que Dijkstra
                ok &= a0.ordenExploracion().equals(d.ordenExploracion());        // A* con h=0 ES Dijkstra
                ok &= heuristica.estimar(inicio, fin) <= esperado;               // admisible en el inicio
                if (b.costoTotal() > d.costoTotal()) {
                    bfsMasCaro++;
                }
                if (a.celdasExploradas() < d.celdasExploradas()) {
                    aMenosQueD++;
                }
                sumaBfs += b.celdasExploradas();
                sumaDijkstra += d.celdasExploradas();
                sumaAStar += a.celdasExploradas();
            } else {
                sinRuta++;
            }
            ok &= esConsistente(lab, heuristica, fin);                           // h(a) <= costo(b) + h(b) en todo el laberinto
            if (!ok) {
                fallos++;
                System.out.println("FALLA en el caso " + i + " (" + filas + "x" + cols + ") de " + inicio + " a " + fin
                        + " | esperado " + esperado + " | Dijkstra " + d.costoTotal() + " | A* " + a.costoTotal());
            }
        }

        System.out.println("Casos: " + casos + " | con ruta: " + conRuta + " | sin ruta: " + sinRuta);
        System.out.println("BFS dio una ruta más cara que Dijkstra en " + bfsMasCaro + " casos");
        System.out.println("A* exploró estrictamente menos celdas que Dijkstra en " + aMenosQueD + " casos");
        if (conRuta > 0) {
            System.out.printf("Promedio de celdas exploradas -> BFS: %.1f | Dijkstra: %.1f | A*: %.1f%n",
                    sumaBfs / (double) conRuta, sumaDijkstra / (double) conRuta, sumaAStar / (double) conRuta);
            System.out.printf("A* explora en promedio %.1f%% menos celdas que Dijkstra%n",
                    100.0 * (sumaDijkstra - sumaAStar) / sumaDijkstra);
        }
        System.out.println("RESUMEN: " + fallos + " fallos");
    }

    /** Comprueba h(a) <= costo de entrar a b + h(b) para toda arista (a, b) del laberinto. */
    private static boolean esConsistente(Laberinto lab, Heuristica h, Celda meta) {
        for (Celda a : celdasLibres(lab)) {
            for (Celda b : lab.vecinos(a)) {
                if (h.estimar(a, meta) > lab.costo(b.fila(), b.col()) + h.estimar(b, meta)) {
                    return false;
                }
            }
        }
        return true;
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

    /** Método ingenuo: relaja todas las celdas una y otra vez hasta que ya no mejora nada. */
    private static int costoReferencia(Laberinto lab, Celda inicio, Celda fin) {
        int[][] d = new int[lab.filas()][lab.columnas()];
        for (int[] fila : d) {
            Arrays.fill(fila, INF);
        }
        d[inicio.fila()][inicio.col()] = 0;
        boolean cambio = true;
        while (cambio) {
            cambio = false;
            for (int f = 0; f < lab.filas(); f++) {
                for (int c = 0; c < lab.columnas(); c++) {
                    if (!lab.esTransitable(f, c) || d[f][c] == INF) {
                        continue;
                    }
                    for (Celda v : lab.vecinos(new Celda(f, c))) {
                        int nuevo = d[f][c] + lab.costo(v.fila(), v.col());
                        if (nuevo < d[v.fila()][v.col()]) {
                            d[v.fila()][v.col()] = nuevo;
                            cambio = true;
                        }
                    }
                }
            }
        }
        int resultado = d[fin.fila()][fin.col()];
        return resultado == INF ? -1 : resultado;
    }

    private static boolean rutaValida(Laberinto lab, List<Celda> ruta, Celda inicio, Celda fin) {
        if (ruta.isEmpty() || !ruta.get(0).equals(inicio) || !ruta.get(ruta.size() - 1).equals(fin)) {
            return false;
        }
        for (int i = 1; i < ruta.size(); i++) {
            if (!lab.vecinos(ruta.get(i - 1)).contains(ruta.get(i))) {
                return false;
            }
        }
        return true;
    }
}
