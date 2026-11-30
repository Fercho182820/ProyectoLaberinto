package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Utilidades compartidas por todos los buscadores (BFS, Dijkstra, A*). */
final class Rutas {

    private Rutas() { }   // clase de utilidades: no se instancia

    /** Falla rápido, con mensaje claro, si los datos de entrada no sirven para buscar. */
    static void validar(Laberinto lab, Celda inicio, Celda fin) {
        Objects.requireNonNull(lab, "El laberinto no puede ser null");
        validarCelda(lab, inicio, "inicio");
        validarCelda(lab, fin, "fin");
    }

    private static void validarCelda(Laberinto lab, Celda c, String nombre) {
        Objects.requireNonNull(c, "La celda de " + nombre + " no puede ser null");
        boolean dentro = c.fila() >= 0 && c.fila() < lab.filas()
                && c.col() >= 0 && c.col() < lab.columnas();
        if (!dentro) {
            throw new IllegalArgumentException("El " + nombre + " está fuera del laberinto: " + c);
        }
        if (!lab.esTransitable(c.fila(), c.col())) {
            throw new IllegalArgumentException("El " + nombre + " es una pared: " + c);
        }
    }

    /** Sigue los predecesores desde fin hasta inicio y devuelve la ruta en orden inicio -> fin. */
    static List<Celda> reconstruir(Celda[][] padre, Celda fin) {
        List<Celda> ruta = new ArrayList<>();
        for (Celda c = fin; c != null; c = padre[c.fila()][c.col()]) {
            ruta.add(c);
        }
        Collections.reverse(ruta);
        return ruta;
    }

    /** Suma de costos de la ruta, sin contar la celda de inicio. */
    static int costo(Laberinto lab, List<Celda> ruta) {
        int total = 0;
        for (int i = 1; i < ruta.size(); i++) {
            Celda c = ruta.get(i);
            total += lab.costo(c.fila(), c.col());
        }
        return total;
    }
}
