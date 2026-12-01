package UNAM.ICO.representacion;

import UNAM.ICO.modelo.Celda;
import java.util.List;
 //Los buscadores solo conocen esta interfaz.
public interface Laberinto {
    int filas();
    int columnas();

    boolean esTransitable(int fila, int col);

    int costo(int fila, int col);

    List<Celda> vecinos (Celda actual);

     /**
      * Celdas transitables adyacentes (arriba, abajo, izquierda, derecha), en ese orden.
      * Precondición: actual es transitable. Para una celda no transitable el resultado
      * no está definido y depende de la representación.
      */
}
