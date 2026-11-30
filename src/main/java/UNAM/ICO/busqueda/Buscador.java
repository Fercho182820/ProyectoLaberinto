package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;

/** Contrato de todo algoritmo de búsqueda de ruta (BFS, Dijkstra, A*, ...). */
public interface Buscador {
    /**
     * Busca la ruta de inicio a fin.
     * Precondición: inicio y fin son celdas transitables del laberinto.
     * Postcondición: no modifica el laberinto; mide su propio tiempo.
     */
    Resultado buscar(Laberinto lab, Celda inicio, Celda fin);

    String nombre();
}
