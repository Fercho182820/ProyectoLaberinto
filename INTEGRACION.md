# Qué cambió al unir el código de A con el de B

Se movió todo al paquete `UNAM.ICO` con la estructura de Maven (`src/main/java`) y se unificó el modelo.
La lógica de A (Kruskal, Union-Find, ciclos extra, selección de inicio y fin, corridas, imágenes) **no se modificó**.

## Cambios en los archivos de A
| Archivo | Cambio | Motivo |
|---|---|---|
| Todos los de `generacion/` | `package generacion;` pasó a `package UNAM.ICO.generacion;` | Un solo paquete raíz |
| `Posicion` | **Eliminada**: se usa `modelo.Celda`. `columna()` pasó a `col()` | Una sola clase de coordenadas para todo el proyecto |
| `Laberinto` (de A) | Renombrada a `Escenario` (laberinto + inicio + fin) | Evita confundirla con la interfaz `representacion.Laberinto` |
| `Escenario` | Nuevo método `laberinto()` que entrega una `MatrizLaberinto`, y `matrizDesde(int[][])` | Puente hacia los buscadores |
| `Escenario.costoDeRuta` | La adyacencia se comprueba con `sonAdyacentes` | Se elimina `distanciaManhattan` |
| `SelectorInicioFin` | La distancia mínima entre inicio y fin usa la distancia en línea recta | Se elimina `distanciaManhattan` |
| `EjecutorCorridas` | Usa `Buscador.buscar(...)` y `Resultado` del proyecto común; opción de matriz o grafo; calentamiento previo; tiempo como mediana de 7 ejecuciones; el CSV agrega la columna `representacion` y `celdas_exploradas` reemplaza a `nodos_explorados` | Integrar los algoritmos de B |
| `PruebasGeneracion` | Nombres actualizados y dos pruebas nuevas (contrato del generador y puente hacia la matriz) | Cobertura de la integración |
| `Main` | Ahora tiene modo interactivo, `evidencias` y `benchmark` | Cumplir tamaño configurable, selección manual de inicio y fin, y visualización |

## Archivos nuevos
| Archivo | Descripción |
|---|---|
| `generacion/GeneradorKruskal` | Implementa la interfaz `Generador` usando el `GeneradorLaberinto` de A (valida impar y mínimo 15) |
| `ModoInteractivo` | Interfaz de consola |
| `Benchmark` | Comparación por tamaño y por porcentaje de ciclos |

## Archivos de A que se descartan
`busqueda/Buscador.java` y `busqueda/ResultadoBusqueda.java` (el contrato propuesto): se sustituyen por `busqueda.Buscador` y
`modelo.Resultado`, que ya usan BFS, Dijkstra y A*.
