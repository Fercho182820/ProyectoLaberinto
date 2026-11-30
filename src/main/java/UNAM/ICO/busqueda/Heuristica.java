package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;

/**
 * Estimación del costo restante entre una celda y la meta (la usa A*).
 * Debe ser admisible: nunca sobreestimar el costo real.
 */
public interface Heuristica {
    int estimar(Celda actual, Celda meta);
}
