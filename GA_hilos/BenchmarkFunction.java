package GA_hilos;

public class BenchmarkFunction {

    public enum FunctionType {
        SPHERE, RASTRIGIN, ACKLEY, ROSENBROCK, GRIEWANK
    }

    private FunctionType type;
    private int dimensions;

    public BenchmarkFunction(FunctionType type, int dimensions) {
        this.type = type;
        this.dimensions = dimensions;
    }

    public double evaluate(double[] x) {
        switch (type) {
            case SPHERE: return sphere(x);
            case RASTRIGIN: return rastrigin(x);
            case ACKLEY: return ackley(x);
            case ROSENBROCK: return rosenbrock(x);
            case GRIEWANK: return griewank(x);
            default: throw new IllegalArgumentException("Unknown function type");
        }
    }

    private double sphere(double[] x) {
        double sum = 0;
        for (double xi : x) sum += xi * xi;
        return sum;
    }

    private double rastrigin(double[] x) {
        double sum = 10 * dimensions;
        for (double xi : x) sum += (xi * xi - 10 * Math.cos(2 * Math.PI * xi));
        return sum;
    }

    private double ackley(double[] x) {
        double sumSq = 0, sumCos = 0;
        for (double xi : x) {
            sumSq += xi * xi;
            sumCos += Math.cos(2 * Math.PI * xi);
        }
        double term1 = -20 * Math.exp(-0.2 * Math.sqrt(sumSq / dimensions));
        double term2 = -Math.exp(sumCos / dimensions);
        return term1 + term2 + 20 + Math.E;
    }

    private double rosenbrock(double[] x) {
        double sum = 0;
        for (int i = 0; i < dimensions - 1; i++) {
            sum += 100 * Math.pow(x[i + 1] - x[i] * x[i], 2) + Math.pow(x[i] - 1, 2);
        }
        return sum;
    }

    private double griewank(double[] x) {
        double sum = 0, prod = 1;
        for (int i = 0; i < dimensions; i++) {
            sum += (x[i] * x[i]) / 4000;
            prod *= Math.cos(x[i] / Math.sqrt(i + 1));
        }
        return sum - prod + 1;
    }

    public double[] getRandomSolution(double min, double max) {
        double[] solution = new double[dimensions];
        for (int i = 0; i < dimensions; i++) {
            solution[i] = min + Math.random() * (max - min);
        }
        return solution;
    }
}