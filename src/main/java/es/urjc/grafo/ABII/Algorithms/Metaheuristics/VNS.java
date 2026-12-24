package es.urjc.grafo.ABII.Algorithms.Metaheuristics;

import es.urjc.grafo.ABII.Algorithms.Constructive.GreedyRandomizedConstructive;
import es.urjc.grafo.ABII.Algorithms.LocalSearch.SwapLocalSearch;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Búsqueda de Vecindad Variable Básica (BVNS, <i>Basic Variable Neighborhood Search</i>).
 * <p>
 * Esquema:
 * <pre>
 *   s  = constructivo(alpha = 0.3) + búsqueda local
 *   k  = kMin
 *   mientras quede tiempo:
 *       s' = shake(s, k)            // k intercambios aleatorios entre hábitats distintos
 *       s''= búsqueda local(s')
 *       si f(s'') > f(s):  s = s'', k = kMin       // movimiento
 *       si no:             k = k + kStep            // cambio de vecindad
 *                          si k > kMax: k = kMin
 * </pre>
 * La vecindad N_k(s) es el conjunto de soluciones alcanzables desde s aplicando k
 * intercambios. El tamaño máximo de la perturbación se fija en un 10 % del número de humanos.
 */
public class VNS {

    private final Random random;

    public VNS(Random random) {
        this.random = random;
    }

    public GroupingState run(Instance instance, TimeBudget budget) {
        int n = instance.getNumberOfElements();
        int kMin = 1;
        int kMax = Math.max(2, n / 10);
        int kStep = Math.max(1, kMax / 10);

        SwapLocalSearch localSearch = new SwapLocalSearch(random);
        GroupingState best = new GreedyRandomizedConstructive(0.3, random).construct(instance);
        localSearch.improve(best, budget);

        GroupingState current = new GroupingState(best);
        int k = kMin;
        while (!budget.isOver()) {
            shake(current, k);
            localSearch.improve(current, budget);
            if (current.getValue() > best.getValue() + 1e-9) {
                best.copyFrom(current);
                k = kMin;
            } else {
                current.copyFrom(best);
                k += kStep;
                if (k > kMax) {
                    k = kMin;
                }
            }
        }
        return best;
    }

    /** Perturbación: k intercambios aleatorios entre humanos de hábitats distintos. */
    private void shake(GroupingState s, int k) {
        int n = s.getNumberOfElements();
        for (int t = 0; t < k; t++) {
            int i = random.nextInt(n);
            int j = random.nextInt(n);
            while (s.getGroup(i) == s.getGroup(j)) {
                j = random.nextInt(n);
            }
            s.applySwap(i, j);
        }
    }
}
