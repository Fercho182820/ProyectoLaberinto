package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.MatrizLaberinto;

import java.util.ArrayList;
import java.util.List;

/**
 * Escenario de una corrida: un laberinto como matriz de enteros más su inicio y su fin.
 * La matriz usa:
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
public final class Escenario {

    public static final int PARED = 0;

    private final int[][] celdas;
    private final Celda inicio;
    private final Celda fin;

    public Escenario(int[][] matriz, Celda inicio, Celda fin) {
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
        if (!esTransitable(inicio.fila(), inicio.col())) {
            throw new IllegalArgumentException("El inicio " + inicio + " no es una celda transitable");
        }
        if (!esTransitable(fin.fila(), fin.col())) {
            throw new IllegalArgumentException("El fin " + fin + " no es una celda transitable");
        }
        if (inicio.equals(fin)) {
            throw new IllegalArgumentException("El inicio y el fin deben ser distintos");
        }
        this.inicio = inicio;
        this.fin = fin;
        celdas[inicio.fila()][inicio.col()] = 1;
        celdas[fin.fila()][fin.col()] = 1;
    }

    public int filas() {
        return celdas.length;
    }

    public int columnas() {
        return celdas[0].length;
    }

    public Celda inicio() {
        return inicio;
    }

    public Celda fin() {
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
    public int costoDeRuta(List<Celda> ruta) {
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
            Celda anterior = ruta.get(i - 1);
            Celda actual = ruta.get(i);
            if (!sonAdyacentes(anterior, actual)) {
                throw new IllegalArgumentException("Salto inválido entre " + anterior + " y " + actual);
            }
            if (!esTransitable(actual.fila(), actual.col())) {
                throw new IllegalArgumentException("La ruta atraviesa una pared en " + actual);
            }
            total += celdas[actual.fila()][actual.col()];
        }
        return total;
    }

    public String toTexto() {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < filas(); f++) {
            for (int c = 0; c < columnas(); c++) {
                if (f == inicio.fila() && c == inicio.col()) {
                    sb.append('S');
                } else if (f == fin.fila() && c == fin.col()) {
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

    public static Escenario desdeTexto(String texto) {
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
        Celda ini = null;
        Celda fin = null;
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
                        ini = new Celda(f, c);
                    } else {
                        if (fin != null) {
                            throw new IllegalArgumentException("Hay más de una 'E'");
                        }
                        fin = new Celda(f, c);
                    }
                } else {
                    throw new IllegalArgumentException("Carácter no válido '" + ch + "' en (" + f + "," + c + ")");
                }
            }
        }
        if (ini == null || fin == null) {
            throw new IllegalArgumentException("Falta la 'S' o la 'E'");
        }
        return new Escenario(matriz, ini, fin);
    }

    /** Dos celdas son adyacentes si están a un paso en horizontal o vertical (sin diagonales). */
    private static boolean sonAdyacentes(Celda a, Celda b) {
        return Math.abs(a.fila() - b.fila()) + Math.abs(a.col() - b.col()) == 1;
    }

    /**
     * Puente hacia la representación común del proyecto: construye una MatrizLaberinto nueva
     * con las mismas paredes y costos, lista para pasarla a cualquier Buscador.
     */
    public MatrizLaberinto laberinto() {
        return matrizDesde(celdas);
    }

    /** Convierte una matriz de enteros (0 = pared, 1-9 = costo) en una MatrizLaberinto. */
    public static MatrizLaberinto matrizDesde(int[][] matriz) {
        MatrizLaberinto resultado = new MatrizLaberinto(matriz.length, matriz[0].length);
        for (int f = 0; f < matriz.length; f++) {
            for (int c = 0; c < matriz[f].length; c++) {
                if (matriz[f][c] != PARED) {
                    resultado.abrir(f, c, matriz[f][c]);
                }
            }
        }
        return resultado;
    }
}
