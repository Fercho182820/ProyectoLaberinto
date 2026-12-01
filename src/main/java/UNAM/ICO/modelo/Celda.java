package UNAM.ICO.modelo;

/** Coordenada (fila, columna) dentro del laberinto. Inmutable. */
public record Celda(int fila, int col) {

    @Override
    public String toString() {
        return "(" + fila + "," + col + ")";
    }
}
