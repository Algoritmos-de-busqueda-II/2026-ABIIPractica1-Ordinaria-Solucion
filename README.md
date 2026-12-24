# Solución de referencia — Práctica 1 (convocatoria ordinaria): El Parque de Conservación Humana

| | |
|---|---|
| **Autores** | Sergio Cavero Díaz, José Manuel Colmenar Verdugo, Eduardo García Pardo, Javier Yuste Moure [REVISAR] |
| **Fecha** | 24 de diciembre de 2026 |
| **Asignatura** | Algoritmos de Búsqueda II — Grado en Inteligencia Artificial |
| **Institución** | Universidad Rey Juan Carlos |
| **Depósito** | BURJC Digital (https://burjcdigital.urjc.es) y Software Heritage (SWHID pendiente) — Handle: https://hdl.handle.net/10115/544177 |
| **Licencia** | MIT (ver [LICENSE](LICENSE)) |

> Material docente en abierto de la Universidad Rey Juan Carlos.

## Qué práctica resuelve

Este repositorio contiene la **solución de referencia** de la **Práctica 1 de la convocatoria ordinaria** de la asignatura
*Algoritmos de Búsqueda II* (curso 2026-27): **«El Parque de Conservación Humana»**. El enunciado pide metaheurísticas del **Bloque II – Algoritmos trayectoriales**, con al menos una técnica de construcción de soluciones iniciales y una técnica de búsqueda; aquí se resuelve con **GRASP** (algoritmo 1, obligatorio) y **VNS** (algoritmo 2, opcional).

El proyecto parte de la plantilla que se entregó al estudiantado
(`Algoritmos-de-busqueda-II/2026-ABIIPractica1Template`, Java 21 + Maven) y respeta todas sus reglas: las
clases originales de `Model` y la carpeta `src/test` de la plantilla no se han modificado (solo
se han añadido clases y pruebas nuevas), y `Algorithm1`/`Algorithm2` implementan la interfaz
`Algorithm`.

## El problema

Hay que repartir $M$ humanos en exactamente $G$ hábitats del mismo tamaño $S = M/G$
maximizando la heterogeneidad total, es decir, la suma de las heterogeneidades $d_{ij}$ entre
cada par de humanos que comparten hábitat:

$$
\max Z = \sum_{g=1}^{G} \sum_{i=1}^{M} \sum_{j=i+1}^{M} d_{ij}\, x_{ig}\, x_{jg}
\quad \text{s.a.} \quad \sum_{g} x_{ig} = 1 \;\forall i, \qquad \sum_{i} x_{ig} = S \;\forall g .
$$

En la literatura se conoce como *Maximally Diverse Grouping Problem* (MDGP). Una solución se
representa con un vector de $M$ enteros: la posición $i$ indica el hábitat del humano $i$
(formato exigido en el fichero CSV de la entrega).

### Ideas comunes a los dos algoritmos

- **Evaluación incremental** (`Model/GroupingState.java`). Se mantiene la matriz
  `contrib[i][g]` = suma de $d_{ik}$ para los humanos $k$ del hábitat $g$. Con ella, añadir el
  humano $i$ al hábitat $g$ aporta `contrib[i][g]` y el intercambio de dos humanos $i$ (hábitat
  $a$) y $j$ (hábitat $b$) cambia la función objetivo en
  `contrib[i][b] - contrib[i][a] + contrib[j][a] - contrib[j][b] - 2 d(i,j)`: cada movimiento se
  evalúa en $O(1)$ y se aplica en $O(M)$, en lugar de recalcular $O(M^2)$.
- **Vecindario de intercambio** (`Algorithms/LocalSearch/SwapLocalSearch.java`). Como todos los
  hábitats deben tener exactamente $S$ humanos, el movimiento que conserva la factibilidad es
  intercambiar los hábitats de dos humanos. La búsqueda local es de **primera mejora**, recorre
  los humanos en orden aleatorio y para cuando una pasada completa no mejora (óptimo local).
- **Límite de tiempo**: 10 ms por humano, entre 1 s y 10 s por instancia
  (`Algorithms/TimeBudget.java`), muy por debajo de los 60 s permitidos.

## Algoritmos

### Algoritmo 1 — GRASP (`Algorithms/Algorithm1.java`, `Algorithms/Metaheuristics/GRASP.java`)

*Greedy Randomized Adaptive Search Procedure*. Mientras queda tiempo, repite dos fases y se
queda con la mejor solución:

1. **Construcción voraz aleatorizada** (`Algorithms/Constructive/GreedyRandomizedConstructive.java`).
   Se coloca un humano semilla aleatorio en cada hábitat. Después, en cada paso se evalúan todos
   los pares (humano libre $i$, hábitat no lleno $g$) con la ganancia `contrib[i][g]`; la lista
   restringida de candidatos (RCL) contiene los pares con ganancia
   $\geq g_{max} - \alpha (g_{max} - g_{min})$ y se elige uno al azar. Se usa $\alpha = 0{,}25$.
   Coste $O(M^2 G)$ por construcción.
2. **Mejora** con la búsqueda local de intercambio de primera mejora.

### Algoritmo 2 — VNS básica (`Algorithms/Algorithm2.java`, `Algorithms/Metaheuristics/VNS.java`)

*Basic Variable Neighborhood Search*. La solución inicial es una construcción voraz
aleatorizada ($\alpha = 0{,}3$) mejorada con la búsqueda local. Después, mientras queda tiempo:

1. **Agitación** (*shake*): se aplican $k$ intercambios aleatorios entre humanos de hábitats
   distintos (vecindad $N_k$).
2. **Búsqueda local** de intercambio sobre la solución agitada.
3. **Movimiento o cambio de vecindad**: si la nueva solución mejora a la actual se acepta y
   $k = k_{min}$; si no, se vuelve a la mejor y $k = k + k_{step}$ (si $k > k_{max}$, vuelve a
   $k_{min}$).

Parámetros: $k_{min} = 1$, $k_{max} = \max(2, M/10)$, $k_{step} = \max(1, k_{max}/10)$.

Además se incluye `Algorithms/Constructive/RandomConstructive.java`, el constructivo aleatorio
con el que el enunciado obtiene los valores de referencia.

## Cómo compilar y ejecutar

Requisitos: Java 21 o superior y Maven 3.

```bash
# Compilar y ejecutar todas las pruebas (las de la plantilla y las añadidas).
# Las pruebas de Algorithm1Test y Algorithm2Test ejecutan cada algoritmo sobre todas las
# instancias, por lo que tardan aproximadamente 40 s cada una.
mvn package

# Solo compilar, sin pruebas
mvn -DskipTests package

# Experimentación: ejecuta los dos algoritmos sobre todas las instancias y escribe
# results/GRASP.csv, results/VNS.csv (formato de entrega del enunciado) y results/resultados.md
java -cp target/classes es.urjc.grafo.ABII.Experiments.Main src/main/resources/instances/test results
```

Los algoritmos usan una semilla fija (`20252026`), pero se detienen por tiempo, así que los
resultados pueden variar ligeramente entre ejecuciones y máquinas. Los constructores
`Algorithm1(semilla, milisegundos)` y `Algorithm2(semilla, milisegundos)` permiten cambiar la
semilla y el límite de tiempo.

## Estructura del código

```
src/main/java/es/urjc/grafo/ABII/
├── Algorithms/
│   ├── Algorithm.java, Algorithm1.java (GRASP), Algorithm2.java (VNS)
│   ├── TimeBudget.java                     límite de tiempo
│   ├── Constructive/GreedyRandomizedConstructive.java, RandomConstructive.java
│   ├── LocalSearch/SwapLocalSearch.java
│   └── Metaheuristics/GRASP.java, VNS.java
├── Experiments/Main.java                   experimentación y ficheros de entrega
└── Model/
    ├── Instance.java, Solution.java, Evaluator.java   (plantilla, sin cambios)
    └── GroupingState.java                 solución con evaluación incremental (añadida)
src/test/java/
├── Algorithm1Test.java, Algorithm2Test.java, AlgorithmGeneralTest.java   (plantilla, sin cambios)
└── GroupingStateTest.java   (pruebas añadidas)
results/                 CSV de entrega y tabla de resultados generados con Experiments.Main
```

## Resultados

Una ejecución de cada algoritmo por instancia con la configuración por defecto, en un
Apple M3 Pro con 18 GB de RAM, macOS 15 y Java 24 (GraalVM CE). La columna *Referencia* contiene
los valores que el enunciado exige igualar o superar (maximización) (son los mismos que usan las pruebas de la plantilla y
el fichero `Comparacion.xlsx`). La desviación se calcula como (valor − referencia) / referencia; un valor positivo indica que se supera la referencia.

| Instancia | M | G | Referencia | GRASP F.O. | Desv. (%) | Tiempo (s) | VNS F.O. | Desv. (%) | Tiempo (s) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Humanos1.txt | 60 | 6 | 24876 | 25208.44 | +1.34 | 1.00 | 25228.25 | +1.42 | 1.00 |
| Humanos2.txt | 120 | 10 | 58963 | 60193.90 | +2.09 | 1.20 | 60247.35 | +2.18 | 1.20 |
| Humanos3.txt | 240 | 12 | 385404 | 391207.02 | +1.51 | 2.40 | 391389.45 | +1.55 | 2.40 |
| Humanos4.txt | 480 | 20 | 869743 | 882876.59 | +1.51 | 4.80 | 883186.10 | +1.55 | 4.80 |
| Humanos5.txt | 12 | 4 | 1000 | 1000 | +0.00 | 1.00 | 1000 | +0.00 | 1.00 |
| Humanos6.txt | 60 | 6 | 15736 | 19123 | +21.52 | 1.00 | 19123 | +21.52 | 1.00 |
| Humanos7.txt | 960 | 24 | 954258 | 1188715 | +24.57 | 9.60 | 1205030 | +26.28 | 9.60 |
| Humanos8.txt | 240 | 12 | 120243 | 152765.89 | +27.05 | 2.40 | 154996.14 | +28.90 | 2.40 |
| Humanos9.txt | 480 | 20 | 287381 | 368556.55 | +28.25 | 4.80 | 372733.66 | +29.70 | 4.80 |
| Humanos10.txt | 480 | 20 | 284624 | 367284.45 | +29.04 | 4.80 | 373089.26 | +31.08 | 4.80 |

Los dos algoritmos superan la referencia en todas las instancias (en `Humanos5.txt`, con solo 12 humanos, la igualan) y emplean, en total, unos 42 s para las 10 instancias, frente a los 600 s permitidos. Las mayores mejoras (más del 20 %) aparecen en las instancias cuyas heterogeneidades son enteras (`Humanos6` a `Humanos10`).
Los ficheros `results/*.csv` siguen el formato de entrega del enunciado (cabecera
`Nombre;Apellidos;DNI;Metaheurística` y una línea `instancia;valor;tiempo (s);solución` por
instancia). El fichero `Comparacion.xlsx` de la plantilla se conserva sin rellenar.

## Uso de inteligencia artificial

El código, las pruebas añadidas y este README se han desarrollado con ayuda de un asistente de
inteligencia artificial generativa (Claude, de Anthropic), a partir de los enunciados oficiales y
de la plantilla de la práctica. Los autores han revisado el código y los resultados [REVISAR].

## Licencia

Distribuido bajo la licencia MIT. Consulte el fichero [LICENSE](LICENSE).
