//https://github.com/suryamaris/Modified-Cheapest-Insertion-Heuristic-1/blob/master/app/src/main/java/com/example/finding/MainActivity.java

package algorithms;
import model.Point;
import java.util.*;

public class CheapestInsertion {

    private final List<Integer> path; // -> ordem do caminhos de cidades
    private final boolean[] visited; // -> cidades visitadas
    private final List<Point> points;

    public CheapestInsertion(final double[][] distanceMatrix, final List<Point> points, final int startCity) {
        this.points = points;
        int numCities = distanceMatrix.length;
        path = new ArrayList<>();
        visited = new boolean[numCities];

        int startIndex = getIndexOfCity(startCity);

        // ----------------------------------------------------------------------------
        // -> este algoritmo procura a cidade mais afastada do index porque é uma boa prática para cobrir melhor o mapa
        int farthestIndex = -1;
        double maxDist = -1;
        for (int i = 0; i < numCities; i++) {
            if (i != startIndex && distanceMatrix[startIndex][i] > maxDist) {
                maxDist = distanceMatrix[startIndex][i];
                farthestIndex = i;
            }
        }

        // ----------------------------------------------------------------------------
        // Inicializar o ciclo
        path.add(startIndex);
        path.add(farthestIndex);
        path.add(startIndex);
        visited[startIndex] = true;
        visited[farthestIndex] = true;

        while (path.size() < numCities) { // -> enquanto ainda existirem cidades para visitar
            int bestInsertPos = -1;
            int bestCity = -1;
            double minCost = Double.MAX_VALUE;

            // ----------------------------------------------------------------------------
            // -> este for basicamente serve para para percorrer todas as cidades do caminho e escolher a cidade que aumenta menos o custo
            for (int city = 0; city < numCities; city++) {
                if (visited[city] == false) {
                    for (int i = 0; i < path.size() - 1; i++) {
                        int a = path.get(i);
                        int b = path.get(i + 1);
                        double cost = distanceMatrix[a][city] + distanceMatrix[city][b] - distanceMatrix[a][b];

                        if (cost < minCost) {
                            minCost = cost;
                            bestInsertPos = i + 1;
                            bestCity = city;
                        }
                    }
                }
            }

            // ----------------------------------------------------------------------------
            // -> mete a cidade e a variável visited passa a ser true
            path.add(bestInsertPos, bestCity); //Vai á posição e coloca a cidade nessa posição do array
            visited[bestCity] = true;
            // ----------------------------------------------------------------------------
        }
    }

    public int[] getPath() {
        int[] result = new int[path.size()];
        for (int i = 0; i < path.size(); i++) {
            result[i] = path.get(i);
        }
        return result;
    }

    private int getIndexOfCity(int cityId) {
        for (int i = 0; i < points.size(); i++) {
            if (points.get(i).getId() == cityId) {
                return i;
            }
        }
        throw new IllegalArgumentException("Cidade com ID " + cityId + " não encontrada.");
    }

}
