package GA_hilos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GeneticAlgorithm {
    private BenchmarkFunction function;
    private double minRange;
    private double maxRange;
    private Random rand = new Random();

    public GeneticAlgorithm(BenchmarkFunction function, double minRange, double maxRange) {
        this.function = function;
        this.minRange = minRange;
        this.maxRange = maxRange;
    }

    public Chromosome run() {
        List<Chromosome> population = new ArrayList<>();
        for (int i = 0; i < GAConfig.POPULATION_SIZE; i++) {
            population.add(new Chromosome(function, minRange, maxRange));
        }

        Chromosome best = population.get(0);

        for (int gen = 0; gen < GAConfig.GENERATIONS; gen++) {
            List<Chromosome> newPopulation = new ArrayList<>();
            best = getBest(population);
            newPopulation.add(best);

            while (newPopulation.size() < GAConfig.POPULATION_SIZE) {
                Chromosome parent1 = tournamentSelection(population);
                Chromosome parent2 = tournamentSelection(population);

                Chromosome child;
                if (rand.nextDouble() < GAConfig.CROSSOVER_RATE) {
                    child = Chromosome.crossover(parent1, parent2);
                } else {
                    child = new Chromosome(parent1.getGenes(), function, minRange, maxRange);
                }

                child.mutate(GAConfig.MUTATION_RATE);
                newPopulation.add(child);
            }

            population = newPopulation;
        }

        return getBest(population);
    }

    private Chromosome getBest(List<Chromosome> population) {
        Chromosome best = population.get(0);
        for (Chromosome c : population) {
            if (c.getFitness() < best.getFitness()) {
                best = c;
            }
        }
        return best;
    }

    private Chromosome tournamentSelection(List<Chromosome> population) {
        int tournamentSize = 3;
        Chromosome best = population.get(rand.nextInt(population.size()));
        for (int i = 1; i < tournamentSize; i++) {
            Chromosome contender = population.get(rand.nextInt(population.size()));
            if (contender.getFitness() < best.getFitness()) {
                best = contender;
            }
        }
        return best;
    }
}