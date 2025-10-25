package GA_hilos;

import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {
        //mostrar configuración en consola
        GAConfig.printConfig();

        //crear pool de hilos
        //ExecutorService es una interfaz que representa un pool de hilos
        ExecutorService executor = Executors.newFixedThreadPool(GAConfig.getAvailableThreads());

        BenchmarkFunction.FunctionType[] functions = {
            BenchmarkFunction.FunctionType.SPHERE,
            BenchmarkFunction.FunctionType.RASTRIGIN,
            BenchmarkFunction.FunctionType.ACKLEY,
            BenchmarkFunction.FunctionType.ROSENBROCK,
            BenchmarkFunction.FunctionType.GRIEWANK
        };

        // Almacenar los resultados de cada función
        @SuppressWarnings("unchecked")
        Future<String>[] results = new Future[functions.length];
        
        for (int i = 0; i < functions.length; i++) {
            final BenchmarkFunction.FunctionType type = functions[i];
            results[i] = executor.submit(() -> {
                // Arrays para almacenar resultados de los 30 experimentos
                double[] fitnessResults = new double[GAConfig.EXPERIMENTS];
                long[] experimentTimes = new long[GAConfig.EXPERIMENTS];
                long totalTime = 0;
                
                BenchmarkFunction bf = new BenchmarkFunction(type, GAConfig.DIMENSIONS);
                double minRange, maxRange;

                switch (type) {
                    case SPHERE:
                    case RASTRIGIN:
                        minRange = -5.12; maxRange = 5.12; break;
                    case ACKLEY:
                        minRange = -32.768; maxRange = 32.768; break;
                    case ROSENBROCK:
                        minRange = -2.048; maxRange = 2.048; break;
                    case GRIEWANK:
                        minRange = -600; maxRange = 600; break;
                    default:
                        minRange = -5; maxRange = 5;
                }

                // Ejecutar 30 experimentos
                Chromosome bestOverall = null;
                for (int exp = 0; exp < GAConfig.EXPERIMENTS; exp++) {
                    long startTime = System.currentTimeMillis();
                    
                    GeneticAlgorithm ga = new GeneticAlgorithm(bf, minRange, maxRange);
                    Chromosome best = ga.run();
                    
                    long endTime = System.currentTimeMillis();
                    long experimentTime = endTime - startTime;
                    experimentTimes[exp] = experimentTime;
                    totalTime += experimentTime;
                    
                    fitnessResults[exp] = best.getFitness();
                    
                    // Guardar el mejor de todos los experimentos
                    if (bestOverall == null || best.getFitness() < bestOverall.getFitness()) {
                        bestOverall = best;
                    }
                }

                // Calcular estadísticas
                double sum = 0, min = fitnessResults[0], max = fitnessResults[0];
                for (double fitness : fitnessResults) {
                    sum += fitness;
                    if (fitness < min) min = fitness;
                    if (fitness > max) max = fitness;
                }
                double average = sum / GAConfig.EXPERIMENTS;
                
                // Calcular desviación estándar
                double variance = 0;
                for (double fitness : fitnessResults) {
                    variance += Math.pow(fitness - average, 2);
                }
                double stdDev = Math.sqrt(variance / GAConfig.EXPERIMENTS);

                // Construir el resultado con estadísticas y tabla
                StringBuilder result = new StringBuilder();
                result.append("\n");
                for (int j = 0; j < 80; j++) result.append("=");
                result.append("\n=== FUNCIÓN: ").append(type).append(" ===\n");
                for (int j = 0; j < 80; j++) result.append("=");
                result.append("\n");
                
                // Tabla de resultados de los 30 experimentos
                result.append("\n┌─────────────┬─────────────────┬──────────────┐\n");
                result.append("│ Experimento │ Fitness         │ Tiempo (ms)  │\n");
                result.append("├─────────────┼─────────────────┼──────────────┤\n");
                
                // Mostrar cada experimento con su tiempo real
                for (int exp = 0; exp < GAConfig.EXPERIMENTS; exp++) {
                    result.append(String.format("│     %2d      │ %13.6f   │     %4d     │\n", 
                        exp + 1, fitnessResults[exp], experimentTimes[exp]));
                }
                result.append("└─────────────┴─────────────────┴──────────────┘\n");
                
                // Estadísticas resumidas
                result.append("\n┌─────────────────────────┬─────────────────┐\n");
                result.append("│ ESTADÍSTICA             │ VALOR           │\n");
                result.append("├─────────────────────────┼─────────────────┤\n");
                result.append(String.format("│ Experimentos            │       %2d        │\n", GAConfig.EXPERIMENTS));
                result.append(String.format("│ MEJOR fitness           │ %13.6f   │\n", min));
                result.append(String.format("│ PROMEDIO fitness        │ %13.6f   │\n", average));
                result.append(String.format("│ PEOR fitness            │ %13.6f   │\n", max));
                result.append(String.format("│ Desviación estándar     │ %13.6f   │\n", stdDev));
                result.append(String.format("│ Tiempo promedio (ms)    │       %4d      │\n", totalTime / GAConfig.EXPERIMENTS));
                result.append(String.format("│ Tiempo total (ms)       │       %4d      │\n", totalTime));
                result.append("└─────────────────────────┴─────────────────┘\n");
                
                // Mejor solución encontrada
                result.append("\nMEJOR SOLUCIÓN ENCONTRADA:\n");
                result.append("┌");
                for (int j = 0; j < bestOverall.getGenes().length; j++) {
                    result.append("──────────");
                    if (j < bestOverall.getGenes().length - 1) result.append("┬");
                }
                result.append("┐\n│");
                
                for (int j = 0; j < bestOverall.getGenes().length; j++) {
                    result.append(String.format(" Gen %-2d  ", j + 1));
                    if (j < bestOverall.getGenes().length - 1) result.append("│");
                }
                result.append("│\n├");
                
                for (int j = 0; j < bestOverall.getGenes().length; j++) {
                    result.append("──────────");
                    if (j < bestOverall.getGenes().length - 1) result.append("┼");
                }
                result.append("┤\n│");
                
                for (double g : bestOverall.getGenes()) {
                    result.append(String.format("%8.4f  │", g));
                }
                result.append("\n└");
                
                for (int j = 0; j < bestOverall.getGenes().length; j++) {
                    result.append("──────────");
                    if (j < bestOverall.getGenes().length - 1) result.append("┴");
                }
                result.append("┘\n\n");
                
                // Generar tabla CSV para fácil exportación
                result.append("DATOS EN FORMATO CSV (para copiar a Excel):\n");
                result.append("Experimento,Fitness,Tiempo_ms\n");
                for (int exp = 0; exp < GAConfig.EXPERIMENTS; exp++) {
                    result.append(String.format("%d,%.6f,%d\n", 
                        exp + 1, fitnessResults[exp], experimentTimes[exp]));
                }
                result.append("\n");
                
                return result.toString();
            });
        }
        
        // Esperar a que todos los hilos terminen y mostrar resultados en orden
        StringBuilder header = new StringBuilder("\n");
        for (int i = 0; i < 60; i++) header.append("=");
        System.out.println(header.toString());
        System.out.println("           RESULTADOS DEL BENCHMARK");
        header = new StringBuilder();
        for (int i = 0; i < 60; i++) header.append("=");
        System.out.println(header.toString());
        
        for (int i = 0; i < results.length; i++) {
            try {
                System.out.print(results[i].get()); // Imprime cada resultado en orden
            } catch (Exception e) {
                System.err.println("Error procesando función " + functions[i] + ": " + e.getMessage());
            }
        }

        executor.shutdown();
        try {
            executor.awaitTermination(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}