//https://github.com/nandan7198/TSP-Solver/blob/main/TSPSolver.java


package algorithms;

import java.util.*;

public class TwoOpt {
    private double totalTraveledDistance;
    double[][] distanceMatrix;

    public List<Integer> twoOpt(double[][] distanceMatrix, List<Integer> path, double totalTraveledDistance) {
        this.totalTraveledDistance = totalTraveledDistance;
        this.distanceMatrix = distanceMatrix;

        List<Integer> newPath;
        double bestCost = totalTraveledDistance;
        double newCost;
        int swaps = 1;

        int size = path.size();
        while (swaps != 0) { //Enquanto existir alterações
            swaps = 0;
            for (int i = 1; i < size - 2; i++) {  //Até à ante-penultima cidade pois a utlima é de regresso ao inicio
                int currentI = path.get(i);
                int nextI = path.get(i + 1);
                int previousI = path.get(i - 1);

                for (int j = i + 1; j < size - 1; j++) { //Até à penultima cidade pois a utlima é de regresso ao inicio
                    int currentJ = path.get(j);
                    int nextJ = path.get(j + 1);
                    int previousJ = path.get(j - 1);

                    if (distanceMatrix[previousI][currentI] + distanceMatrix[currentJ][nextJ] > distanceMatrix[previousI][currentJ] + distanceMatrix[currentI][nextJ]) {

                        double oldDistance = distanceMatrix[path.get(i - 1)][path.get(i)] + distanceMatrix[path.get(j)][path.get(j + 1)];
                        double newDistance = distanceMatrix[path.get(i - 1)][path.get(j)] + distanceMatrix[path.get(i)][path.get(j + 1)];
                        newCost = bestCost - oldDistance + newDistance;

                        if (newCost < bestCost) {
                            path = swapCities(path, i, j);
                            bestCost = newCost;
                            swaps++;
                            break;
                        }
                    }
                }
            }
        }

        this.totalTraveledDistance = bestCost;

        //System.out.println("After 2-OPT Distance is: " + totalTraveledDistance);

        return path;
    }

    private List<Integer> swapCities(List<Integer> path, int i, int j) {
        //System.out.println("Swapping " + path.get(i) + " and " + path.get(j));

        List<Integer> newPath =  new ArrayList<>();
        int size = path.size();

        for (int c = 0; c <= i - 1; c++) { // Path igual até chegar ao i - 1
            newPath.add(path.get(c));
        }

        int count = 0;
        for (int c = i; c <= j; c++) { // adiciona os elementos na ordem inversa
            newPath.add(path.get(j - count));
            count++;
        }

        for (int c = j + 1; c < size; c++) { //adiciona os restantes elementos
            newPath.add(path.get(c));
        }
        //System.out.println("Path: " + path);
        //System.out.println("NewPath: " + newPath);
        return newPath;
    }

    private double calcNewCost(List<Integer> path){
        double dist = 0;
        int size = path.size();
        for (int i = 0; i < size - 1; i++) {
            dist += distanceMatrix[path.get(i)][path.get(i+1)];
        }

        return dist;
    }

    public double getTotalTraveledDistance() {
        return totalTraveledDistance;
    }
}
