package UNAM.ICO.generacion;

/**
 * Estructura Union-Find (conjuntos disjuntos) con compresión de caminos
 * y unión por rango. Es la pieza que permite a Kruskal detectar ciclos
 * en tiempo casi constante.
 */
public final class UnionFind {

    private final int[] padre;
    private final int[] rango;
    private int componentes;

    public UnionFind(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n no puede ser negativo");
        }
        padre = new int[n];
        rango = new int[n];
        componentes = n;
        for (int i = 0; i < n; i++) {
            padre[i] = i;
        }
    }

    /** Devuelve el representante del conjunto de x (con compresión de caminos). */
    public int encontrar(int x) {
        int raiz = x;
        while (padre[raiz] != raiz) {
            raiz = padre[raiz];
        }
        while (padre[x] != raiz) {
            int siguiente = padre[x];
            padre[x] = raiz;
            x = siguiente;
        }
        return raiz;
    }

    /**
     * Une los conjuntos de a y b.
     *
     * @return true si estaban en conjuntos distintos (se unieron);
     *         false si ya estaban conectados (unirlos crearía un ciclo).
     */
    public boolean unir(int a, int b) {
        int ra = encontrar(a);
        int rb = encontrar(b);
        if (ra == rb) {
            return false;
        }
        if (rango[ra] < rango[rb]) {
            padre[ra] = rb;
        } else if (rango[ra] > rango[rb]) {
            padre[rb] = ra;
        } else {
            padre[rb] = ra;
            rango[ra]++;
        }
        componentes--;
        return true;
    }

    public boolean conectados(int a, int b) {
        return encontrar(a) == encontrar(b);
    }

    public int componentes() {
        return componentes;
    }
}
