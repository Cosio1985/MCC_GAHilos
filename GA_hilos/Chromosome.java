    package GA_hilos;

import java.util.Random;

public class Chromosome {
    private double[] genes;
    private double fitness;
    private BenchmarkFunction function;
    private double minRange;
    private double maxRange;
    private static final Random rand = new Random();

    public Chromosome(BenchmarkFunction function, double minRange, double maxRange) {
        this.function = function;
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.genes = function.getRandomSolution(minRange, maxRange);
        evaluateFitness();
    }

    public Chromosome(double[] genes, BenchmarkFunction function, double minRange, double maxRange) {
        this.genes = genes;
        this.function = function;
        this.minRange = minRange;
        this.maxRange = maxRange;
        evaluateFitness();
    }

    public void evaluateFitness() {
        this.fitness = function.evaluate(genes);
    }

    public double getFitness() {
        return fitness;
    }

    public double[] getGenes() {
        return genes;
    }

    public void mutate(double mutationRate) {
        for (int i = 0; i < genes.length; i++) {
            if (rand.nextDouble() < mutationRate) {
                genes[i] = minRange + rand.nextDouble() * (maxRange - minRange);
            }
        }
        evaluateFitness();
    }

    public static Chromosome crossover(Chromosome parent1, Chromosome parent2) {
        double[] childGenes = new double[parent1.genes.length];
        for (int i = 0; i < childGenes.length; i++) {
            childGenes[i] = (rand.nextDouble() < 0.5) ? parent1.genes[i] : parent2.genes[i];
        }
        return new Chromosome(childGenes, parent1.function, parent1.minRange, parent1.maxRange);
    }
}