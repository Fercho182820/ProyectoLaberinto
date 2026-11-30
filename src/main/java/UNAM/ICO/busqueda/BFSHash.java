package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** BFS que guarda visitadas y predecesores en un HashMap (variante para comparar con BFS). */
public class BFSHash implements Buscador {

    @Override
    public String nombre() {
        return "BFS (HashMap)";
    }

    @Override
    public Resultado buscar(Laberinto lab, Celda inicio, Celda fin) {
        Rutas.validar(lab, inicio, fin);
        long t0 = System.nanoTime();

        // Clave = celda alcanzada, valor = celda de la que se llegó.
        // containsKey(celda) cumple el papel de "ya fue visitada".
        Map<Celda, Celda> padre = new HashMap<>();
        List<Celda> orden = new ArrayList<>();
        Deque<Celda> cola = new ArrayDeque<>();

        padre.put(inicio, null);
        cola.add(inicio);
        boolean encontrada = false;

        while (!cola.isEmpty()) {
            Celda actual = cola.poll();
            orden.add(actual);
            if (actual.equals(fin)) {
                encontrada = true;
                break;
            }
            for (Celda vecino : lab.vecinos(actual)) {
                if (!padre.containsKey(vecino)) {
                    padre.put(vecino, actual);
                    cola.add(vecino);
                }
            }
        }

        List<Celda> ruta = List.of();
        int costo = 0;
        if (encontrada) {
            List<Celda> inversa = new ArrayList<>();
            for (Celda c = fin; c != null; c = padre.get(c)) {
                inversa.add(c);
            }
            Collections.reverse(inversa);
            ruta = inversa;
            costo = Rutas.costo(lab, ruta);
        }
        long tiempo = System.nanoTime() - t0;
        return new Resultado(encontrada, ruta, costo, orden, tiempo, nombre());
    }
}
