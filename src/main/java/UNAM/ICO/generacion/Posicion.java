package generacion;

/** Coordenada (fila, columna) dentro de la matriz del laberinto. */
public record Posicion(int fila, int columna) {

    public int distanciaManhattan(Posicion otra) {
        return Math.abs(fila - otra.fila) + Math.abs(columna - otra.columna);
    }

    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
