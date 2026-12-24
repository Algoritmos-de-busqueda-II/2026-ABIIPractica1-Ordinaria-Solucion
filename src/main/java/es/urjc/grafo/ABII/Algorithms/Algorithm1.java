package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Algorithms.Metaheuristics.GRASP;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.Random;

/**
 * Algoritmo metaheurístico 1 (obligatorio): GRASP con búsqueda local de intercambio.
 * Ver {@link GRASP} para la descripción completa.
 */
public class Algorithm1 implements Algorithm {

    /** Parámetro alpha de la RCL (0 = voraz, 1 = aleatorio). */
    private static final double ALPHA = 0.25;

    private final long seed;
    private final long timeLimitMillis;

    /** Configuración por defecto: semilla fija y límite de tiempo según el tamaño. */
    public Algorithm1() {
        this(20252026L, -1);
    }

    /**
     * @param seed            semilla del generador aleatorio
     * @param timeLimitMillis límite de tiempo por instancia en ms (negativo = valor por defecto)
     */
    public Algorithm1(long seed, long timeLimitMillis) {
        this.seed = seed;
        this.timeLimitMillis = timeLimitMillis;
    }

    public Solution run(Instance instance) {
        long millis = timeLimitMillis > 0 ? timeLimitMillis
                : TimeBudget.defaultMillis(instance.getNumberOfElements());
        GRASP grasp = new GRASP(ALPHA, new Random(seed));
        return grasp.run(instance, TimeBudget.ofMillis(millis)).toSolution();
    }

    public String toString() {
        return "GRASP";
    }
}
