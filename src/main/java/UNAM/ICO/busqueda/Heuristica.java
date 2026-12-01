package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;

/**
 * Estimación del costo restante entre una celda y la meta (la usa A*).
 * Para que A* garantice la ruta óptima debe ser admisible (nunca sobreestimar
 * el costo real) y consistente (h(a) <= costo de ir de a a b + h(b)).
 */
public interface Heuristica {
    int estimar(Celda actual, Celda meta);

    String nombre();
}
