package UNAM.ICO.representacion;

import UNAM.ICO.modelo.Celda;
import java.util.List;

/**
 * Contrato que debe cumplir cualquier representación del laberinto
 * (matriz, grafo, etc.). Los buscadores solo conocen esta interfaz.
 */
public interface Laberinto {
    int filas();
    int columnas();

    /** true si la celda está dentro del laberinto y no es pared. */
    boolean esTransitable(int fila, int col);

    /** Costo de entrar a la celda (>= 1). Precondición: esTransitable(fila, col). */
    int costo(int fila, int col);

    /**
     * Celdas transitables adyacentes (arriba, abajo, izquierda, derecha), en ese orden.
     * Precondición: actual es transitable. Para una celda no transitable el resultado
     * no está definido y depende de la representación.
     */
    List<Celda> vecinos(Celda actual);
}
