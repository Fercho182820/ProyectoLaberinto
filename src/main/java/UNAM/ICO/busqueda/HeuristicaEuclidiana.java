package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;

/**
 * Distancia en línea recta entre la celda y la meta, redondeada hacia abajo.
 * Cualquier camino real mide al menos esa distancia en pasos y cada paso cuesta como
 * mínimo 1, así que la estimación nunca supera el costo real (es admisible).
 * Además es consistente: un paso acerca o aleja la estimación a lo más 1, que es el
 * costo mínimo de entrar a una celda.
 */
public class HeuristicaEuclidiana implements Heuristica {

    @Override
    public int estimar(Celda actual, Celda meta) {
        long dFila = actual.fila() - meta.fila();
        long dCol = actual.col() - meta.col();
        return (int) Math.sqrt(dFila * dFila + dCol * dCol);   // el (int) trunca: redondeo hacia abajo
    }

    @Override
    public String nombre() {
        return "Euclidiana";
    }
}
