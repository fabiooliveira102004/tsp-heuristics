// https://simasware.wordpress.com/2013/07/04/implementacao-do-algoritmo-vizinho-mais-proximo-nearest-neighbor/

package algorithms;
import model.Point;

import java.util.*;

public class NearestNeighbor {

    private final List<Integer> path;           // Caminho com a ordem das cidades visitadas
    private final boolean[] visited;            // Cidades já visitadas
    private final List<Point> points;

    public NearestNeighbor(final double[][] distanceMatrix, final List<Point> points, final int startCity) { //construtor(entradas){
        // Guarda os pontos e prepara as estruturas
        this.points = points;
        int numCities = distanceMatrix.length;
        path = new ArrayList<>();
        visited = new boolean[numCities];

        // Adiciona a cidade inicial
        int startIndex = getIndexOfCity(startCity);
        path.add(startIndex);
        visited[startIndex] = true;

        int currentIndex = startIndex; // começa a partir da cidade inicial

        // Constrói o caminho até visitar todas as cidades
        while (path.size() < numCities) {
            int nextCityIndex = findNearestCity(distanceMatrix[currentIndex], numCities);

            if (nextCityIndex != -1) {
                path.add(nextCityIndex);
                visited[nextCityIndex] = true;
                currentIndex = nextCityIndex;
            }
        }

        path.add(startIndex); // Depois de visitar todas, volta à cidade inicial para fechar o circuito

        //System.out.println("Path: "+ path);
    }

    // Procura a cidade mais próxima que ainda não foi visitada
    private int findNearestCity(double[] distancesFromCurrent, int numCities) {
        double minDistance = Integer.MAX_VALUE;
        int nearestCityIndex = -1;

        for (int city = 0; city < numCities; city++) {
            if (!visited[city] && distancesFromCurrent[city] < minDistance) {
                minDistance = distancesFromCurrent[city];
                nearestCityIndex = city;
            }
        }

        return nearestCityIndex;
    }

    // Getter para obter o caminho final como array
    public int[] getPath() {
        int[] result = new int[path.size()];
        for (int i = 0; i < path.size(); i++) {
            result[i] = path.get(i);
        }
        return result;
    }

    // Procura o índice interno a partir do ID
    private int getIndexOfCity(int cityId) {
        for (int i = 0; i < points.size(); i++) {
            if (points.get(i).getId() == cityId) {
                return i;
            }
        }
        throw new IllegalArgumentException("Cidade com ID " + cityId + " não encontrada.");
    }
}
