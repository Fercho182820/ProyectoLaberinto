package UNAM.ICO.generacion;

import UNAM.ICO.representacion.Laberinto;

/** Contrato de todo generador de laberintos (Kruskal, Prim, ...). */
public interface Generador {
    /**
     * Genera un laberinto resoluble.
     * Precondición: filas y columnas impares y >= 15.
     * Postcondición: todas las celdas libres están conectadas entre sí.
     *
     * @param semilla permite reproducir exactamente el mismo laberinto
     */
    Laberinto generar(int filas, int columnas, long semilla);

    String nombre();
}
