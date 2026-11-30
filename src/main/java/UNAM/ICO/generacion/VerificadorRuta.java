package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import java.util.List;

/**
 * Comprobación independiente de una ruta: la usa el ejecutor de corridas para
 * contrastar lo que declara cada algoritmo con lo que realmente cuesta su ruta.
 */
public final class VerificadorRuta {

    private VerificadorRuta() {
    }

    /**
     * Verifica que la ruta empiece en 'inicio', termine en 'fin', avance de a una
     * celda en horizontal/vertical y no atraviese paredes; devuelve su costo
     * (suma de costos de las celdas a las que se entra, sin contar la de inicio).
     *
     * @throws IllegalArgumentException si la ruta no es válida
     */
    public static int costo(Laberinto lab, List<Celda> ruta, Celda inicio, Celda fin) {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta está vacía");
        }
        if (!ruta.get(0).equals(inicio)) {
            throw new IllegalArgumentException("La ruta no empieza en el inicio " + inicio);
        }
        if (!ruta.get(ruta.size() - 1).equals(fin)) {
            throw new IllegalArgumentException("La ruta no termina en el fin " + fin);
        }
        int total = 0;
        for (int i = 1; i < ruta.size(); i++) {
            Celda anterior = ruta.get(i - 1);
            Celda actual = ruta.get(i);
            int salto = Math.abs(anterior.fila() - actual.fila()) + Math.abs(anterior.col() - actual.col());
            if (salto != 1) {
                throw new IllegalArgumentException("Salto inválido entre " + anterior + " y " + actual);
            }
            if (!lab.esTransitable(actual.fila(), actual.col())) {
                throw new IllegalArgumentException("La ruta atraviesa una pared en " + actual);
            }
            total += lab.costo(actual.fila(), actual.col());
        }
        return total;
    }
}
