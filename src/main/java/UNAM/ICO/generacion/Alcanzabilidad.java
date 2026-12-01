package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Utilidad propia de generacion/ para comprobar conectividad con un BFS simple,
 * sin depender del paquete busqueda/.
 */
public final class Alcanzabilidad {

    private static final int[][] MOVIMIENTOS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private Alcanzabilidad() {
    }

    /** Cuántas celdas transitables se pueden alcanzar desde 'origen' (incluida ella). */
    public static int contarAlcanzables(int[][] matriz, Celda origen) {
        return recorrer(matriz, origen, null);
    }

    public static boolean hayCamino(int[][] matriz, Celda origen, Celda destino) {
        return recorrer(matriz, origen, destino) < 0;
    }

    /** Devuelve -1 si encontró 'destino'; si no, la cantidad de celdas visitadas. */
    private static int recorrer(int[][] matriz, Celda origen, Celda destino) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        if (!transitable(matriz, origen.fila(), origen.col())) {
            return 0;
        }
        boolean[][] visitada = new boolean[filas][columnas];
        Deque<Celda> cola = new ArrayDeque<>();
        cola.add(origen);
        visitada[origen.fila()][origen.col()] = true;
        int visitadas = 0;
        while (!cola.isEmpty()) {
            Celda actual = cola.poll();
            visitadas++;
            if (actual.equals(destino)) {
                return -1;
            }
            for (int[] mov : MOVIMIENTOS) {
                int f = actual.fila() + mov[0];
                int c = actual.col() + mov[1];
                if (transitable(matriz, f, c) && !visitada[f][c]) {
                    visitada[f][c] = true;
                    cola.add(new Celda(f, c));
                }
            }
        }
        return visitadas;
    }

    private static boolean transitable(int[][] matriz, int f, int c) {
        return f >= 0 && f < matriz.length && c >= 0 && c < matriz[0].length && matriz[f][c] != Escenario.PARED;
    }
}
