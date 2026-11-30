package generacion;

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
    public static int contarAlcanzables(int[][] matriz, Posicion origen) {
        return recorrer(matriz, origen, null);
    }

    public static boolean hayCamino(int[][] matriz, Posicion origen, Posicion destino) {
        return recorrer(matriz, origen, destino) < 0;
    }

    /** Devuelve -1 si encontró 'destino'; si no, la cantidad de celdas visitadas. */
    private static int recorrer(int[][] matriz, Posicion origen, Posicion destino) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        if (!transitable(matriz, origen.fila(), origen.columna())) {
            return 0;
        }
        boolean[][] visitada = new boolean[filas][columnas];
        Deque<Posicion> cola = new ArrayDeque<>();
        cola.add(origen);
        visitada[origen.fila()][origen.columna()] = true;
        int visitadas = 0;
        while (!cola.isEmpty()) {
            Posicion actual = cola.poll();
            visitadas++;
            if (actual.equals(destino)) {
                return -1;
            }
            for (int[] mov : MOVIMIENTOS) {
                int f = actual.fila() + mov[0];
                int c = actual.columna() + mov[1];
                if (transitable(matriz, f, c) && !visitada[f][c]) {
                    visitada[f][c] = true;
                    cola.add(new Posicion(f, c));
                }
            }
        }
        return visitadas;
    }

    private static boolean transitable(int[][] matriz, int f, int c) {
        return f >= 0 && f < matriz.length && c >= 0 && c < matriz[0].length && matriz[f][c] != Laberinto.PARED;
    }
}
