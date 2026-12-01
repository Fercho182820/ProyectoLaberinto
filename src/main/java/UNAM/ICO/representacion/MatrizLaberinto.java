package UNAM.ICO.representacion;

import UNAM.ICO.modelo.Celda;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Laberinto representado con dos matrices: tipo de celda (0/1) y costo de pisarla. */
public class MatrizLaberinto implements Laberinto {

    public static final int LIBRE = 0;
    public static final int PARED = 1;

    /** Costo máximo por celda (acuerdo del equipo: 1 a 9). Evita desbordar la suma de costos. */
    public static final int MAX_COSTO = 9;

    /** Tope de celdas para fallar con un mensaje claro en lugar de agotar la memoria. */
    public static final long MAX_CELDAS = 4_000_000L;

    // Orden: arriba, abajo, izquierda, derecha
    private static final int[][] DIRECCIONES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final int filas;
    private final int columnas;
    private final int[][] celdas;   // 0 = libre, 1 = pared
    private final int[][] costos;   // costo de pisar la celda (0 si es pared, nunca se lee)

    /** Crea un laberinto de filas x columnas con TODAS las celdas como pared. */
    public MatrizLaberinto(int filas, int columnas) {
        if (filas < 3 || columnas < 3) {
            throw new IllegalArgumentException("El laberinto debe ser al menos de 3x3");
        }
        if ((long) filas * columnas > MAX_CELDAS) {   // long: evita el desbordamiento de int
            throw new IllegalArgumentException("El laberinto excede el máximo de " + MAX_CELDAS + " celdas");
        }
        this.filas = filas;
        this.columnas = columnas;
        this.celdas = new int[filas][columnas];
        this.costos = new int[filas][columnas];
        for (int[] fila : celdas) {
            Arrays.fill(fila, PARED);
        }
    }

    /** Convierte una celda en espacio libre con el costo indicado (de 1 a MAX_COSTO). */
    public void abrir(int fila, int col, int costo) {
        if (!enRango(fila, col)) {
            throw new IllegalArgumentException("Fuera de rango: (" + fila + "," + col + ")");
        }
        if (costo < 1 || costo > MAX_COSTO) {
            throw new IllegalArgumentException("El costo debe estar entre 1 y " + MAX_COSTO);
        }
        celdas[fila][col] = LIBRE;
        costos[fila][col] = costo;
    }

    private boolean enRango(int fila, int col) {
        return fila >= 0 && fila < filas && col >= 0 && col < columnas;
    }

    @Override public int filas() { return filas; }
    @Override public int columnas() { return columnas; }

    @Override
    public boolean esTransitable(int fila, int col) {
        return enRango(fila, col) && celdas[fila][col] == LIBRE;
    }

    @Override
    public int costo(int fila, int col) {
        if (!esTransitable(fila, col)) {
            throw new IllegalArgumentException("La celda (" + fila + "," + col + ") no es transitable");
        }
        return costos[fila][col];
    }

    @Override
    public List<Celda> vecinos(Celda actual) {
        Objects.requireNonNull(actual, "La celda no puede ser null");
        List<Celda> resultado = new ArrayList<>(4);
        for (int[] d : DIRECCIONES) {
            int nf = actual.fila() + d[0];
            int nc = actual.col() + d[1];
            if (esTransitable(nf, nc)) {
                resultado.add(new Celda(nf, nc));
            }
        }
        return resultado;
    }

    /**
     * Fábrica para pruebas: '#' = pared, '1'..'9' = celda libre con ese costo.
     * Todas las filas deben tener la misma longitud.
     */
    public static MatrizLaberinto desdeTexto(String... plano) {
        if (plano == null || plano.length == 0 || plano[0] == null) {
            throw new IllegalArgumentException("El plano no puede estar vacío");
        }
        int filas = plano.length;
        int columnas = plano[0].length();
        MatrizLaberinto m = new MatrizLaberinto(filas, columnas);
        for (int f = 0; f < filas; f++) {
            if (plano[f] == null || plano[f].length() != columnas) {
                throw new IllegalArgumentException("La fila " + f + " tiene longitud distinta");
            }
            for (int c = 0; c < columnas; c++) {
                char ch = plano[f].charAt(c);
                if (ch == '#') continue;
                if (ch >= '1' && ch <= '9') {
                    m.abrir(f, c, ch - '0');
                } else {
                    throw new IllegalArgumentException("Carácter inválido: " + ch);
                }
            }
        }
        return m;
    }
}
