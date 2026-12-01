package UNAM.ICO.modelo;

import java.util.List;
import java.util.Objects;

/**
 * Resultado de una búsqueda. Inmutable: las listas se copian y no se pueden modificar.
 *
 * @param encontrada        true si existe ruta entre inicio y fin
 * @param ruta              celdas de inicio a fin (vacía si no se encontró)
 * @param costoTotal        suma de costos de las celdas de la ruta, sin contar la de inicio
 * @param ordenExploracion  celdas expandidas, en el orden en que se visitaron
 * @param tiempoNanos       duración medida de la búsqueda
 * @param algoritmo         nombre del algoritmo, para los reportes
 */
public record Resultado(boolean encontrada,
                        List<Celda> ruta,
                        int costoTotal,
                        List<Celda> ordenExploracion,
                        long tiempoNanos,
                        String algoritmo) {

    public Resultado {
        // Copia defensiva: nadie puede alterar el resultado desde afuera.
        ruta = List.copyOf(Objects.requireNonNull(ruta, "La ruta no puede ser null"));
        ordenExploracion = List.copyOf(Objects.requireNonNull(ordenExploracion, "El orden de exploración no puede ser null"));
        Objects.requireNonNull(algoritmo, "El nombre del algoritmo no puede ser null");
    }

    public int longitudRuta()     { return ruta.size(); }
    public int celdasExploradas() { return ordenExploracion.size(); }
    public double tiempoMs()      { return tiempoNanos / 1_000_000.0; }
}
