# Proyecto: Laberintos aleatorios con búsqueda de ruta óptima (Java)

Estructura de Datos - UNAM FES Aragón (ICO). Proyecto en equipo de 2 personas.

Genera laberintos aleatorios siempre resolubles (Kruskal con Union-Find, costos de 1 a 9 y ciclos extra) y
encuentra la ruta de menor costo con BFS, Dijkstra y A*, sobre una matriz o sobre un grafo intercambiables.

## Requisitos
- Java 17 o superior (se usan `record`).
- Maven (IntelliJ) o `compilar.sh`.

En el `pom.xml`, dentro de `<properties>`:

```xml
<maven.compiler.source>17</maven.compiler.source>
<maven.compiler.target>17</maven.compiler.target>
<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
```

## Cómo ejecutar
Desde IntelliJ: ejecutar `UNAM.ICO.Main` con estos argumentos de programa (o sin ninguno):

| Argumentos | Qué hace |
|---|---|
| *(ninguno)* | Modo interactivo en consola: tamaño, semilla, inicio y fin (manual o al azar), matriz o grafo |
| `evidencias [carpeta] [semilla] [matriz\|grafo]` | Las 15 corridas con reporte `.txt`, imágenes `.png` y `resumen.csv` |
| `benchmark [carpeta]` | Tiempos y celdas exploradas por tamaño y por porcentaje de ciclos (CSV) |

Con la terminal, sin Maven:

```
./compilar.sh
java -cp out UNAM.ICO.Main
java -cp out UNAM.ICO.Main evidencias evidencias 2026
java -cp out UNAM.ICO.Main benchmark benchmark
```

La misma semilla produce los mismos laberintos.

## Pruebas (todas deben terminar sin fallos)
| Clase | Qué comprueba |
|---|---|
| `generacion.PruebasGeneracion` | Árbol de expansión, ciclos, costos, semillas, selección de inicio y fin, contrato del generador |
| `busqueda.PruebasRobustez` | Entradas inválidas y extremas contra BFS, Dijkstra y A* (`75 pasan, 0 fallan`) |
| `busqueda.VerificacionCruzada` | BFS, Dijkstra y A* contra un método ingenuo en 500 laberintos (`0 fallos`) |
| `busqueda.VerificacionRepresentaciones` | Matriz y grafo dan resultados idénticos (`0 fallan`) |
| `busqueda.DemoBusqueda` | Demostración sobre un laberinto pequeño |

## Estructura (`src/main/java/UNAM/ICO/`)
| Paquete | Contenido | Responsable |
|---|---|---|
| `modelo` | `Celda`, `Resultado` | Compartido |
| `representacion` | `Laberinto` (interfaz), `MatrizLaberinto`, `GrafoLaberinto` | B |
| `generacion` | `Generador` (interfaz), `GeneradorKruskal`, `GeneradorLaberinto`, `UnionFind`, `Escenario`, `SelectorInicioFin`, `Alcanzabilidad`, `ExportadorImagen`, `EjecutorCorridas` | A |
| `busqueda` | `Buscador` y `Heuristica` (interfaces), `Rutas`, `BFS`, `BFSHash`, `Dijkstra`, `AStar`, `HeuristicaEuclidiana`, `HeuristicaCero` | B |
| `vista` | `VisualizadorAscii` | Compartido |
| raíz | `Main`, `ModoInteractivo`, `Benchmark` | Compartido |

## Acuerdos del equipo
| Tema | Acuerdo |
|---|---|
| Tamaño | Matriz de dimensiones impares y de al menos 15x15; tope técnico de 4 000 000 celdas |
| Matriz de enteros | `0` = pared, `1`-`9` = costo de entrar a la celda |
| Costo de ruta | Se paga al entrar a la celda; no se cuenta la celda de inicio |
| Inicio y fin | Siempre cuestan 1 (así el formato de texto es reversible) |
| Celda explorada | La que sale de la frontera para ser procesada (incluye la meta) |
| Movimiento | 4 direcciones, sin diagonales |
| Semilla | Todo generador recibe una semilla para reproducir laberintos |
| Búsqueda | Arreglos 2D para visitadas, distancias y predecesores; variante con HashMap para comparar |
| Heurística de A* | Distancia en línea recta redondeada hacia abajo (admisible y consistente) |
| Resultado | Inmutable (las listas se copian) |
| Tiempos | Mediana de varias ejecuciones tras un calentamiento de la JVM |
| Git | Una rama por persona, Pull Request y revisión cruzada; nadie hace commit directo a `main` |

## Formato de texto del laberinto
`#` pared, dígito = costo, `S` inicio, `E` fin. `Escenario.desdeTexto(...)` lo carga y `Escenario.costoDeRuta(ruta)`
valida una ruta y devuelve su costo.

```
#####
#S2E#
#####
```
