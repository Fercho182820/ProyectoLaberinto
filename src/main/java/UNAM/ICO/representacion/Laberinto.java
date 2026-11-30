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
}
