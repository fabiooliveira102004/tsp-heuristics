//https://github.com/ozanyerli/tsp3opt/blob/main/tsp3opt.c

package algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ThreeOpt {
    private double totalTraveledDistance; // -> distância total da rota atual
    private double[][] distanceMatrix;    // -> matriz com as distâncias entre todas as cidades

    public List<Integer> threeOpt(double[][] distanceMatrix, List<Integer> path, double initialDistance) {
        this.totalTraveledDistance = initialDistance;
        this.distanceMatrix = distanceMatrix;

        // Guarda a cidade inicial para manter no início/fim
        int startCity = path.get(0);

        // Remove temporariamente o ponto final duplicado de fecho do caminho
        if (path.get(path.size() - 1).equals(startCity)) {
            path.remove(path.size() - 1);
        }

        int numberOfCities = path.size(); //retira o ponto final que é repetido
        boolean improvementFound = true; // -> indica se foi encontrada alguma melhoria na iteração

        // -> continua a tentar melhorar enquanto houver melhorias
        while (improvementFound) {
            improvementFound = false;

            outerLoop:
            //For sem tocar no ponto incial e no ponto final
            for (int i = 1; i < numberOfCities - 5; i++) {
                int cityA = path.get(i);
                int cityB = path.get(i + 1);

                for (int j = i + 2; j < numberOfCities - 3; j++) {
                    int cityC = path.get(j);
                    int cityD = path.get(j + 1);

                    for (int k = j + 2; k < numberOfCities - 1; k++) {
                        if (k + 1 >= numberOfCities - 1) continue; //Se for a ultima cidade não executa este for
                        int cityE = path.get(k);
                        int cityF = path.get(k + 1);

                        // -> escolhe a melhor modificação entre os segmentos selecionados
                        int bestMoveOption = chooseBestMove(cityA, cityB, cityC, cityD, cityE, cityF);


                        // -> se existir uma modificação válida que melhora o caminho
                        if (bestMoveOption != 0) {
                            double delta = calculateDelta(path, bestMoveOption, i, j, k);
                            double newTotalTraveledDistance = totalTraveledDistance + delta;

                            // -> se a nova rota for melhor, guarda-a como solução atual
                            if (newTotalTraveledDistance < totalTraveledDistance) {
                                List<Integer> candidatePath = new ArrayList<>(path); //cópia do caminho
                                applyMove(candidatePath, bestMoveOption, i, j, k); // aplica movimento arestas
                                path.clear();
                                path.addAll(candidatePath);
                                totalTraveledDistance = newTotalTraveledDistance;
                                improvementFound = true;
                                break outerLoop; //sai do loop
                            }
                        }
                    }
                }
            }
        }

        // Garante que o caminho começa com o ponto inicial
        int indexStart = path.indexOf(startCity);
        if (indexStart != 0) {
            Collections.rotate(path, path.size() - indexStart);
        }

        // Refecha o ciclo
        path.add(startCity);

        return path; // -> retorna a melhor rota encontrada
    }

    private double calculateDelta(List<Integer> path, int moveType, int indexA, int indexB, int indexC) {
        int n = path.size();

        int cityA = path.get(indexA);
        int cityB = path.get(indexA + 1);
        int cityC = path.get(indexB);
        int cityD = path.get(indexB + 1);
        int cityE = path.get(indexC);
        int cityF = path.get(indexC + 1) ;


        double removed = distanceMatrix[cityA][cityB] + distanceMatrix[cityC][cityD] + distanceMatrix[cityE][cityF];
        double added;

        switch (moveType) { //alteração do chooseBestMove
            case 1 -> added = distanceMatrix[cityA][cityE] + distanceMatrix[cityB][cityF] + distanceMatrix[cityC][cityD];
            case 2 -> added = distanceMatrix[cityC][cityE] + distanceMatrix[cityD][cityF] + distanceMatrix[cityA][cityB];
            case 3 -> added = distanceMatrix[cityA][cityC] + distanceMatrix[cityB][cityD] + distanceMatrix[cityE][cityF];
            case 4 -> added = distanceMatrix[cityA][cityC] + distanceMatrix[cityB][cityE] + distanceMatrix[cityD][cityF];
            case 5 -> added = distanceMatrix[cityA][cityE] + distanceMatrix[cityD][cityB] + distanceMatrix[cityC][cityF];
            case 6 -> added = distanceMatrix[cityA][cityD] + distanceMatrix[cityE][cityC] + distanceMatrix[cityB][cityF];
            case 7 -> added = distanceMatrix[cityA][cityD] + distanceMatrix[cityE][cityB] + distanceMatrix[cityC][cityF];
            default -> added = removed;
        }

        return added - removed;
    }

    // -> escolhe qual dos 7 movimentos possíveis do 3-OPT traz a maior melhoria
    private int chooseBestMove(int cityA, int cityB, int cityC, int cityD, int cityE, int cityF) {
        double[] improvements = new double[8];

        double originalSegmentDistance = distanceMatrix[cityA][cityB] + distanceMatrix[cityC][cityD] + distanceMatrix[cityE][cityF]; //distancia sem trocas

        // -> calcula o ganho de cada um dos 7 possíveis movimentos (0 é nenhum movimento)
        improvements[0] = 0;
        improvements[1] = distanceMatrix[cityA][cityE] + distanceMatrix[cityB][cityF] + distanceMatrix[cityC][cityD] - originalSegmentDistance; //2-opt A-E B-F
        improvements[2] = distanceMatrix[cityC][cityE] + distanceMatrix[cityD][cityF] + distanceMatrix[cityA][cityB] - originalSegmentDistance; //2-opt C-E D-F
        improvements[3] = distanceMatrix[cityA][cityC] + distanceMatrix[cityB][cityD] + distanceMatrix[cityE][cityF] - originalSegmentDistance; //2-opt A-C B-D
        improvements[4] = distanceMatrix[cityA][cityC] + distanceMatrix[cityB][cityE] + distanceMatrix[cityD][cityF] - originalSegmentDistance; //3-opt
        improvements[5] = distanceMatrix[cityA][cityE] + distanceMatrix[cityD][cityB] + distanceMatrix[cityC][cityF] - originalSegmentDistance; //3-opt
        improvements[6] = distanceMatrix[cityA][cityD] + distanceMatrix[cityE][cityC] + distanceMatrix[cityB][cityF] - originalSegmentDistance; //3-opt
        improvements[7] = distanceMatrix[cityA][cityD] + distanceMatrix[cityE][cityB] + distanceMatrix[cityC][cityF] - originalSegmentDistance; //3-opt

        int bestOption = 0;      // -> índice do movimento que representa a melhor melhoria
        double bestGain = 0;     // -> valor da melhor melhoria (ganho negativo significa melhoria)

        // -> encontra o movimento com o menor custo (maior melhoria)
        for (int i = 1; i < improvements.length; i++) {
            if (improvements[i] < bestGain) {
                bestGain = improvements[i];
                bestOption = i;
            }
        }

        return bestOption;
    }

    // -> aplica o movimento escolhido à rota (inversões de segmentos)
    private void applyMove(List<Integer> path, int moveType, int indexA, int indexB, int indexC) {
        int n = path.size();

        switch (moveType) {
            case 1 -> reverseSegment(path, (indexC + 1) % n, indexA); //troca F-A sucessivo
            case 2 -> reverseSegment(path, (indexB + 1) % n, indexC); //troca D-E sucessivo
            case 3 -> reverseSegment(path, (indexA + 1) % n, indexB); //troca B-C sucessivo
            case 4 -> {
                reverseSegment(path, (indexB + 1) % n, indexC); //troca D-E sucessivo
                reverseSegment(path, (indexA + 1) % n, indexB); //Depois troca B-C sucessivo
            }
            case 5 -> {
                reverseSegment(path, (indexC + 1) % n, indexA); //troca F-A sucessivo
                reverseSegment(path, (indexA + 1) % n, indexB); //Depois troca B-C sucessivo
            }
            case 6 -> {
                reverseSegment(path, (indexC + 1) % n, indexA); //troca F-A sucessivo
                reverseSegment(path, (indexB + 1) % n, indexC); //Depois troca D-E sucessivo
            }
            case 7 -> {
                reverseSegment(path, (indexC + 1) % n, indexA); //troca F-A sucessivo
                reverseSegment(path, (indexA + 1) % n, indexB); //Depois troca B-C sucessivo
                reverseSegment(path, (indexB + 1) % n, indexC); //Depois troca D-E sucessivo
            }
        }
    }

    // -> inverte uma secção circular da rota
    private void reverseSegment(List<Integer> path, int start, int end) {
        int n = path.size();

        if (start == 0 || end == 0 || start == n - 1 || end == n - 1) return;

        while (true) {

            //troca elemento start com end
            int temp = path.get(start);
            path.set(start, path.get(end));
            path.set(end, temp);

            //start == end ou chegar ao fim sai do while
            if (start == end || (start + 1) % n == end) break;

            //aumenta/diminui os valores start e end para continuar o loop e trocar
            start = (start + 1) % n;
            end = (end - 1 + n) % n;
        }
    }



    // -> return da distância total percorrida pela última rota otimizada
    public double getTotalTraveledDistance() {
        return totalTraveledDistance;
    }


}
