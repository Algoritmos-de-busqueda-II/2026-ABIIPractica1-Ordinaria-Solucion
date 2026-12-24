package es.urjc.grafo.ABII.Algorithms.Metaheuristics;

import es.urjc.grafo.ABII.Algorithms.Constructive.GreedyRandomizedConstructive;
import es.urjc.grafo.ABII.Algorithms.LocalSearch.SwapLocalSearch;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * GRASP (<i>Greedy Randomized Adaptive Search Procedure</i>).
 * <p>
 * Cada iteración consta de dos fases independientes:
 * <ol>
 *     <li><b>Construcción</b>: {@link GreedyRandomizedConstructive} con parámetro alpha.</li>
 *     <li><b>Mejora</b>: {@link SwapLocalSearch} (primera mejora, vecindario de intercambio).</li>
 * </ol>
 * Se repiten iteraciones mientras quede tiempo y se devuelve la mejor solución encontrada.
 */
public class GRASP {

    private final double alpha;
    private final Random random;

    /**
     * @param alpha  parámetro de la RCL en [0, 1]; si es negativo se sortea en cada iteración
     * @param random generador de números aleatorios
     */
    public GRASP(double alpha, Random random) {
        this.alpha = alpha;
        this.random = random;
    }

    public GroupingState run(Instance instance, TimeBudget budget) {
        GreedyRandomizedConstructive constructive = new GreedyRandomizedConstructive(alpha, random);
        SwapLocalSearch localSearch = new SwapLocalSearch(random);

        GroupingState best = null;
        do {
            GroupingState current = constructive.construct(instance);
            localSearch.improve(current, budget);
            if (best == null || current.getValue() > best.getValue()) {
                best = current;
            }
        } while (!budget.isOver());
        return best;
    }
}
