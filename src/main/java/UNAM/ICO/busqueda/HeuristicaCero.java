package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;

/** Heurística que siempre vale 0: convierte a A* en Dijkstra. Sirve para verificar la implementación. */
public class HeuristicaCero implements Heuristica {

    @Override
    public int estimar(Celda actual, Celda meta) {
        return 0;
    }

    @Override
    public String nombre() {
        return "h=0";
    }
}
