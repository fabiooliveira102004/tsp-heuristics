//https://github.com/mrwegry/traveling-salesman/tree/master

package algorithms;
import model.Point;
import java.util.*;

public class NearestInsertion {
    private final List<Integer> path; // Ordem das cidades no caminho
    private final boolean[] visited;  // Controle de cidades visitadas
    private final List<Point> points;

    public NearestInsertion(final double[][] distanceMatrix, final List<Point> points, final int startCity) {
        this.points = points;
        int numCities = distanceMatrix.length;
        path = new ArrayList<>();
        visited = new boolean[numCities];

        int startIndex = getIndexOfCity(startCity);

        // Encontrar a cidade mais próxima da cidade inicial
        int nearestIndex = -1;
        double minDist = Double.MAX_VALUE;
        for (int i = 0; i < numCities; i++) {
            if (i != startIndex && distanceMatrix[startIndex][i] < minDist) {
                minDist = distanceMatrix[startIndex][i];
                nearestIndex = i;
            }
        }

        // Adicionar cidade escolhida e cidade mais proxima
        path.add(startIndex);
        path.add(nearestIndex);
        path.add(startIndex); // Fecha o ciclo
        visited[startIndex] = true;
        visited[nearestIndex] = true;

        // Enquanto o caminho não tiver todas as cidades
        while (path.size() < numCities) {
            int nearestCity = -1;
            double nearestDistance = Double.MAX_VALUE;

            // Encontrar cidade não visitada mais próxima de qualquer cidade no caminho
            for (int i = 0; i < numCities; i++) {
                if (visited[i] == false) {
                    for (int city : path) {
                        double dist = distanceMatrix[i][city];
                        if (dist < nearestDistance) {
                            nearestDistance = dist;
                            nearestCity = i;
                        }
                    }
                }
            }

            // Encontrar melhor posição de inserção para essa cidade
            int bestInsertPos = -1;
            double minCost = Double.MAX_VALUE;
            for (int i = 0; i < path.size() - 1; i++) {
                int a = path.get(i);
                int b = path.get(i + 1);
                double cost = distanceMatrix[a][nearestCity] + distanceMatrix[nearestCity][b] - distanceMatrix[a][b];
                if (cost < minCost) {
                    minCost = cost;
                    bestInsertPos = i + 1;
                }
            }

            // Inserir a cidade e marcar como visitada
            path.add(bestInsertPos, nearestCity);
            visited[nearestCity] = true;
        }
    }

    // Retorna o percurso como array de índices
    public int[] getPath() {
        int[] result = new int[path.size()];
        for (int i = 0; i < path.size(); i++) {
            result[i] = path.get(i);
        }
        return result;
    }

    // Obtém o índice da cidade a partir do ID
    private int getIndexOfCity(int cityId) {
        for (int i = 0; i < points.size(); i++) {
            if (points.get(i).getId() == cityId) {
                return i;
            }
        }
        throw new IllegalArgumentException("Cidade com ID " + cityId + " não encontrada.");
    }
}
