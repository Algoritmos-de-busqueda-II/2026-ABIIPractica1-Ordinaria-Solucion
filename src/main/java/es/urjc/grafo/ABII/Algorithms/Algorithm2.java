package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Algorithms.Metaheuristics.VNS;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.Random;

/**
 * Algoritmo metaheurístico 2 (opcional): Búsqueda de Vecindad Variable Básica (BVNS).
 * Ver {@link VNS} para la descripción completa.
 */
public class Algorithm2 implements Algorithm {

    private final long seed;
    private final long timeLimitMillis;

    /** Configuración por defecto: semilla fija y límite de tiempo según el tamaño. */
    public Algorithm2() {
        this(20252026L, -1);
    }

    /**
     * @param seed            semilla del generador aleatorio
     * @param timeLimitMillis límite de tiempo por instancia en ms (negativo = valor por defecto)
     */
    public Algorithm2(long seed, long timeLimitMillis) {
        this.seed = seed;
        this.timeLimitMillis = timeLimitMillis;
    }

    public Solution run(Instance instance) {
        long millis = timeLimitMillis > 0 ? timeLimitMillis
                : TimeBudget.defaultMillis(instance.getNumberOfElements());
        VNS vns = new VNS(new Random(seed));
        return vns.run(instance, TimeBudget.ofMillis(millis)).toSolution();
    }

    public String toString() {
        return "VNS";
    }
}
