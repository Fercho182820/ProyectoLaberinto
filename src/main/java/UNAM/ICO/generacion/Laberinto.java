package generacion;

import java.util.ArrayList;
import java.util.List;

/**
 * Laberinto representado como matriz de enteros:
 * <ul>
 *   <li>0 = pared</li>
 *   <li>1..9 = celda transitable; el número es el costo de entrar a ella</li>
 * </ul>
 * El inicio y el fin siempre tienen costo 1 (así el formato de texto es
 * reversible sin pérdida). El costo de una ruta es la suma de los costos de
 * las celdas a las que se entra, es decir, sin contar la celda de inicio.
 *
 * Formato de texto: '#' pared, dígito 1-9 costo, 'S' inicio, 'E' fin.
 */
public final class Laberinto {

    public static final int PARED = 0;

    private final int[][] celdas;
    private final Posicion inicio;
    private final Posicion fin;

    public Laberinto(int[][] matriz, Posicion inicio, Posicion fin) {
        if (matriz == null || matriz.length == 0 || matriz[0].length == 0) {
            throw new IllegalArgumentException("La matriz no puede estar vacía");
        }
        celdas = new int[matriz.length][];
        for (int f = 0; f < matriz.length; f++) {
            if (matriz[f].length != matriz[0].length) {
                throw new IllegalArgumentException("La matriz debe ser rectangular");
            }
            for (int valor : matriz[f]) {
                if (valor < 0 || valor > 9) {
                    throw new IllegalArgumentException("Valor fuera de 0-9: " + valor);
                }
            }
            celdas[f] = matriz[f].clone();
        }
        if (!esTransitable(inicio.fila(), inicio.columna())) {
            throw new IllegalArgumentException("El inicio " + inicio + " no es una celda transitable");
        }
        if (!esTransitable(fin.fila(), fin.columna())) {
            throw new IllegalArgumentException("El fin " + fin + " no es una celda transitable");
        }
        if (inicio.equals(fin)) {
            throw new IllegalArgumentException("El inicio y el fin deben ser distintos");
        }
        this.inicio = inicio;
        this.fin = fin;
        celdas[inicio.fila()][inicio.columna()] = 1;
        celdas[fin.fila()][fin.columna()] = 1;
    }

    public int filas() {
        return celdas.length;
    }

    public int columnas() {
        return celdas[0].length;
    }

    public Posicion inicio() {
        return inicio;
    }

    public Posicion fin() {
        return fin;
    }

    public boolean enRango(int fila, int columna) {
        return fila >= 0 && fila < filas() && columna >= 0 && columna < columnas();
    }

    public boolean esTransitable(int fila, int columna) {
        return enRango(fila, columna) && celdas[fila][columna] != PARED;
    }

    /** Costo de entrar a la celda (0 si es pared). */
    public int costo(int fila, int columna) {
        return celdas[fila][columna];
    }

    /** Copia de la matriz (para que nadie modifique el laberinto por fuera). */
    public int[][] matriz() {
        int[][] copia = new int[celdas.length][];
        for (int f = 0; f < celdas.length; f++) {
            copia[f] = celdas[f].clone();
        }
        return copia;
    }

    /**
     * Verifica que la ruta sea válida (empieza en el inicio, termina en el fin,
     * pasos de una celda en horizontal/vertical, sin paredes) y devuelve su costo.
     *
     * @throws IllegalArgumentException si la ruta no es válida
     */
    public int costoDeRuta(List<Posicion> ruta) {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta está vacía");
        }
        if (!ruta.get(0).equals(inicio)) {
            throw new IllegalArgumentException("La ruta no empieza en el inicio " + inicio);
        }
        if (!ruta.get(ruta.size() - 1).equals(fin)) {
            throw new IllegalArgumentException("La ruta no termina en el fin " + fin);
        }
        int total = 0;
        for (int i = 1; i < ruta.size(); i++) {
            Posicion anterior = ruta.get(i - 1);
            Posicion actual = ruta.get(i);
            if (anterior.distanciaManhattan(actual) != 1) {
                throw new IllegalArgumentException("Salto inválido entre " + anterior + " y " + actual);
            }
            if (!esTransitable(actual.fila(), actual.columna())) {
                throw new IllegalArgumentException("La ruta atraviesa una pared en " + actual);
            }
            total += celdas[actual.fila()][actual.columna()];
        }
        return total;
    }

    public String toTexto() {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < filas(); f++) {
            for (int c = 0; c < columnas(); c++) {
                if (f == inicio.fila() && c == inicio.columna()) {
                    sb.append('S');
                } else if (f == fin.fila() && c == fin.columna()) {
                    sb.append('E');
                } else if (celdas[f][c] == PARED) {
                    sb.append('#');
                } else {
                    sb.append(celdas[f][c]);
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /**
     * Igual que {@link #toTexto()}, pero marca con '*' las celdas de la ruta
     * (el inicio 'S' y el fin 'E' se conservan). Si la ruta es nula o vacía
     * equivale a toTexto().
     */
    public String toTexto(List<Posicion> ruta) {
        if (ruta == null || ruta.isEmpty()) {
            return toTexto();
        }
        boolean[][] enRuta = new boolean[filas()][columnas()];
        for (Posicion p : ruta) {
            enRuta[p.fila()][p.columna()] = true;
        }
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < filas(); f++) {
            for (int c = 0; c < columnas(); c++) {
                if (f == inicio.fila() && c == inicio.columna()) {
                    sb.append('S');
                } else if (f == fin.fila() && c == fin.columna()) {
                    sb.append('E');
                } else if (celdas[f][c] == PARED) {
                    sb.append('#');
                } else if (enRuta[f][c]) {
                    sb.append('*');
                } else {
                    sb.append(celdas[f][c]);
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static Laberinto desdeTexto(String texto) {
        List<String> lineas = new ArrayList<>();
        for (String linea : texto.split("\\R")) {
            if (!linea.isBlank()) {
                lineas.add(linea.strip());
            }
        }
        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("Texto vacío");
        }
        int[][] matriz = new int[lineas.size()][lineas.get(0).length()];
        Posicion ini = null;
        Posicion fin = null;
        for (int f = 0; f < lineas.size(); f++) {
            String linea = lineas.get(f);
            if (linea.length() != matriz[0].length) {
                throw new IllegalArgumentException("Todas las filas deben tener el mismo largo (fila " + f + ")");
            }
            for (int c = 0; c < linea.length(); c++) {
                char ch = linea.charAt(c);
                if (ch == '#') {
                    matriz[f][c] = PARED;
                } else if (ch >= '1' && ch <= '9') {
                    matriz[f][c] = ch - '0';
                } else if (ch == 'S' || ch == 'E') {
                    matriz[f][c] = 1;
                    if (ch == 'S') {
                        if (ini != null) {
                            throw new IllegalArgumentException("Hay más de una 'S'");
                        }
                        ini = new Posicion(f, c);
                    } else {
                        if (fin != null) {
                            throw new IllegalArgumentException("Hay más de una 'E'");
                        }
                        fin = new Posicion(f, c);
                    }
                } else {
                    throw new IllegalArgumentException("Carácter no válido '" + ch + "' en (" + f + "," + c + ")");
                }
            }
        }
        if (ini == null || fin == null) {
            throw new IllegalArgumentException("Falta la 'S' o la 'E'");
        }
        return new Laberinto(matriz, ini, fin);
    }
}
