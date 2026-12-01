package UNAM.ICO.representacion;

import UNAM.ICO.modelo.Celda;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Laberinto representado como grafo no dirigido con lista de adyacencias.
 * Cada celda libre es un nodo que guarda el costo de entrar a ella y la lista de sus vecinos.
 * Es inmutable: se construye una vez a partir de otro laberinto con {@link #desde(Laberinto)}.
 */
public final class GrafoLaberinto implements Laberinto {

    /** Un nodo del grafo: costo de entrar a la celda y sus vecinos transitables. */
    private record Nodo(int costo, List<Celda> vecinos) { }

    private final int filas;
    private final int columnas;
    private final Map<Celda, Nodo> nodos;   // solo existen las celdas libres

    private GrafoLaberinto(int filas, int columnas, Map<Celda, Nodo> nodos) {
        this.filas = filas;
        this.columnas = columnas;
        this.nodos = nodos;
    }

    /** Convierte cualquier laberinto (por ejemplo una matriz) a su versión en grafo. */
    public static GrafoLaberinto desde(Laberinto origen) {
        Objects.requireNonNull(origen, "El laberinto de origen no puede ser null");
        Map<Celda, Nodo> nodos = new HashMap<>();
        for (int f = 0; f < origen.filas(); f++) {
            for (int c = 0; c < origen.columnas(); c++) {
                if (origen.esTransitable(f, c)) {
                    Celda celda = new Celda(f, c);
                    // List.copyOf conserva el orden de los vecinos y hace la lista inmutable
                    nodos.put(celda, new Nodo(origen.costo(f, c), List.copyOf(origen.vecinos(celda))));
                }
            }
        }
        return new GrafoLaberinto(origen.filas(), origen.columnas(), nodos);
    }

    /** Fábrica de pruebas con el mismo formato que {@link MatrizLaberinto#desdeTexto(String...)}. */
    public static GrafoLaberinto desdeTexto(String... plano) {
        return desde(MatrizLaberinto.desdeTexto(plano));
    }

    @Override public int filas() { return filas; }
    @Override public int columnas() { return columnas; }

    @Override
    public boolean esTransitable(int fila, int col) {
        return nodos.containsKey(new Celda(fila, col));
    }

    @Override
    public int costo(int fila, int col) {
        Nodo nodo = nodos.get(new Celda(fila, col));
        if (nodo == null) {
            throw new IllegalArgumentException("La celda (" + fila + "," + col + ") no es transitable");
        }
        return nodo.costo();
    }

    /** Vecinos de una celda transitable (lista inmutable). Para una celda que no es nodo devuelve vacía. */
    @Override
    public List<Celda> vecinos(Celda actual) {
        Objects.requireNonNull(actual, "La celda no puede ser null");
        Nodo nodo = nodos.get(actual);
        return nodo == null ? List.of() : nodo.vecinos();
    }

    /** Cantidad de nodos (celdas libres). */
    public int cantidadNodos() {
        return nodos.size();
    }

    /** Cantidad de aristas. Cada una aparece en la lista de sus dos extremos, por eso se divide entre 2. */
    public long cantidadAristas() {
        long suma = 0;
        for (Nodo nodo : nodos.values()) {
            suma += nodo.vecinos().size();
        }
        return suma / 2;
    }
}
