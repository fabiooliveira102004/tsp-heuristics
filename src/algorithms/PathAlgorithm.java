package algorithms;

import model.Point;

import java.util.List;

//criado para podermos usar qualquer algoritmo em qualquer sitio
public interface PathAlgorithm
{
    int[] run(double[][] matrix, List<Point> points, int startCity);
}
