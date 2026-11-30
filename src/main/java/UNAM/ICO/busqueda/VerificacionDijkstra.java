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
 * Verificación cruzada: compara Dijkstra contra un método ingenuo e independiente
 * (relajación repetida hasta que nada mejora) en cientos de laberintos aleatorios.
 */
public class VerificacionDijkstra {

    private static final int INF = Integer.MAX_VALUE;

    public static void main(String[] args) {
        int casos = 500;
        Random rnd = new Random(2026);          // semilla fija: la prueba es reproducible
        Buscador bfs = new BFS();
        Buscador dijkstra = new Dijkstra();

        int conRuta = 0, sinRuta = 0, bfsMasCaro = 0, fallos = 0;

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
            Resultado d = dijkstra.buscar(lab, inicio, fin);
            Resultado b = bfs.buscar(lab, inicio, fin);

            boolean ok = d.encontrada() == (esperado >= 0) && b.encontrada() == d.encontrada();
            if (d.encontrada()) {
                conRuta++;
                ok &= d.costoTotal() == esperado;                         // costo mínimo real
                ok &= rutaValida(lab, d.ruta(), inicio, fin);            // ruta contigua y sin paredes
                ok &= Rutas.costo(lab, d.ruta()) == d.costoTotal();      // costo reportado = costo recalculado
                ok &= b.costoTotal() >= d.costoTotal();                  // BFS nunca es más barato
                ok &= b.longitudRuta() <= d.longitudRuta();              // BFS nunca usa más pasos
                if (b.costoTotal() > d.costoTotal()) {
                    bfsMasCaro++;
                }
            } else {
                sinRuta++;
            }
            if (!ok) {
                fallos++;
                System.out.println("FALLA en el caso " + i + " (" + filas + "x" + cols + ") de " + inicio + " a " + fin
                        + " | esperado " + esperado + " | Dijkstra " + d.costoTotal());
            }
        }

        System.out.println("Casos: " + casos + " | con ruta: " + conRuta + " | sin ruta: " + sinRuta);
        System.out.println("Casos donde BFS dio una ruta más cara que Dijkstra: " + bfsMasCaro);
        System.out.println("RESUMEN: " + fallos + " fallos");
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
