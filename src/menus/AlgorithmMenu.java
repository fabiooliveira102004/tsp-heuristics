package menus;
import algorithms.*;

import model.Point;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AlgorithmMenu {

    private boolean useFixedIndex = false;
    private int fixedIndex = 1;

    //MÉTODOS PRIMÁRIOS

    //Mostra o menu de algoritmos ao utilizador e aplica o algoritmo escolhido, pede a cidade inicial.
    public void run(List<List<Point>> pointGroups, List<String> fileNames) {
        useFixedIndex = false;
        showAlgorithmMenuAndRun(pointGroups, fileNames);
    }

    //igual ao run, mas com o index/cidade predefinida a 1
    public void runWithFixedStartIndex(List<List<Point>> pointGroups, List<String> fileNames, int fixedStartIndex) {
        useFixedIndex = true;
        fixedIndex = fixedStartIndex;
        showAlgorithmMenuAndRun(pointGroups, fileNames);
    }

    //igual ao runWithFixedStartIndex mas acrescenta o 2 opt
    public void runWithFixedStartIndexAndTwoOpt(List<List<Point>> pointGroups, List<String> fileNames, int fixedStartIndex) {

        int option = chooseAlgorithmOption();
        if (option == 0) return;

        for (int i = 0; i < pointGroups.size(); i++) {
            List<Point> points = pointGroups.get(i);
            String fileName = fileNames.get(i);

            System.out.println("\n--- Resultado para " + fileName + " ---");

            double[][] distanceMatrix = buildDistanceMatrix(points);
            int startCity = fixedIndex;

            int[] path;
            double totalCost;
            long startTime = System.nanoTime();

            switch (option) {
                case 1:
                    path = new NearestNeighbor(distanceMatrix, points, startCity).getPath();
                    break;
                case 2:
                    path = new CheapestInsertion(distanceMatrix, points, startCity).getPath();
                    break;
                case 3:
                    path = new NearestInsertion(distanceMatrix, points, startCity).getPath();
                    break;
                default:
                    System.out.println("Algoritmo inválido.");
                    return;
            }

            long midTime = System.nanoTime();
            totalCost = printPath(points, path, distanceMatrix);
            double execTimeMs = (midTime - startTime) / 1_000_000.0;
            System.out.printf("-> Tempo de execução (Construtivo): %.3f ms\n", execTimeMs);

            long optStart = System.nanoTime();
            applyTwoOpt(points, distanceMatrix, path, totalCost);
            long optEnd = System.nanoTime();
            double optTimeMs = (optEnd - optStart) / 1_000_000.0;
            System.out.printf("-> Tempo de execução (2-OPT): %.3f ms\n", optTimeMs);
        }
    }

    //igual ao runWithFixedStartIndex mas acrescenta o 3 opt
    public void runWithFixedStartIndexAndThreeOpt(List<List<Point>> pointGroups, List<String> fileNames, int fixedStartIndex) {
        int option = chooseAlgorithmOption();
        if (option == 0) return;

        for (int i = 0; i < pointGroups.size(); i++) {
            List<Point> points = pointGroups.get(i);
            String fileName = fileNames.get(i);

            System.out.println("\n--- Resultado para " + fileName + " ---");

            double[][] distanceMatrix = buildDistanceMatrix(points);
            int startCity = fixedIndex;
            long startTime = System.nanoTime();

            int[] path;
            double totalCost;

            switch (option) {
                case 1:
                    path = new NearestNeighbor(distanceMatrix, points, startCity).getPath();
                    break;
                case 2:
                    path = new CheapestInsertion(distanceMatrix, points, startCity).getPath();
                    break;
                case 3:
                    path = new NearestInsertion(distanceMatrix, points, startCity).getPath();
                    break;
                default:
                    System.out.println("Algoritmo inválido.");
                    return;
            }

            long midTime = System.nanoTime();
            totalCost = calcPathCost(path, distanceMatrix);
            printPath(points, path, distanceMatrix);
            double execTimeMs = (midTime - startTime) / 1_000_000.0;
            System.out.printf("-> Tempo de execução (Construtivo): %.3f ms\n", execTimeMs);

            long optStart = System.nanoTime();
            applyThreeOpt(points, distanceMatrix, path, totalCost);
            long optEnd = System.nanoTime();
            double optTimeMs = (optEnd - optStart) / 1_000_000.0;
            System.out.printf("-> Tempo de execução (3-OPT): %.3f ms\n", optTimeMs);
        }
    }

    // Igual ao runWithFixedStartIndex mas sem aplicar otimização e sem mostrar o menu de otimização
    public void runWithFixedStartIndexNoOpt(List<List<Point>> pointGroups, List<String> fileNames, int fixedStartIndex) {
        int option = chooseAlgorithmOption();
        if (option == 0) return;

        for (int i = 0; i < pointGroups.size(); i++) {
            List<Point> points = pointGroups.get(i);
            String fileName = fileNames.get(i);

            System.out.println("\n--- Resultado para " + fileName + " ---");

            double[][] distanceMatrix = buildDistanceMatrix(points);
            int startCity = fixedStartIndex;

            long startTime = System.nanoTime();

            int[] path;
            switch (option) {
                case 1:
                    path = new NearestNeighbor(distanceMatrix, points, startCity).getPath();
                    break;
                case 2:
                    path = new CheapestInsertion(distanceMatrix, points, startCity).getPath();
                    break;
                case 3:
                    path = new NearestInsertion(distanceMatrix, points, startCity).getPath();
                    break;
                default:
                    System.out.println("Algoritmo inválido.");
                    return;
            }

            long endTime = System.nanoTime();
            double execTimeMs = (endTime - startTime) / 1_000_000.0;

            printPath(points, path, distanceMatrix);
            System.out.printf("-> Tempo de execução (Construtivo): %.3f ms\n", execTimeMs);
        }
    }

    //MÉTODOS SECUNDÁRIOS

    //run ao algoritmo, tempo de execucao, mostra caminho e custo e return o caminho
    private int[] runAndPrint(String label, PathAlgorithm algorithm, List<Point> points, double[][] matrix, int startCity) {
        long startTime = System.nanoTime();
        int[] path = algorithm.run(matrix, points, startCity);
        long endTime = System.nanoTime();
        double execTimeMs = (endTime - startTime) / 1_000_000.0; // -> System.nanoTime() mede em nanosegundos e 1 milhão de nanos = 1 milissegundo.

        double totalCost = printPath(points, path, matrix);
        System.out.printf("-> Tempo de execução (%s): %.3f ms\n", label, execTimeMs);

        return path;
    }

    //menu de algoritmo
    private int chooseAlgorithmOption() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--------------------- MENU DE ALGORITMOS (CONSTRUTIVOS) ---------------------");
        System.out.println("1 - Nearest Neighbor");
        System.out.println("2 - Cheapest Insertion");
        System.out.println("3 - Nearest Insertion");
        System.out.println("0 - Voltar ao menu principal");
        System.out.println("-----------------------------------------------------------------------------");
        System.out.print("Escolha o algoritmo: ");
        return scanner.nextInt();
    }

    //mostra menu de algoritmos, pergunta o index e faz o algoritmo para cada ficheiro
    private void showAlgorithmMenuAndRun(List<List<Point>> pointGroups, List<String> fileNames) {
        int option = chooseAlgorithmOption();
        Scanner scanner = new Scanner(System.in);

        if (option == 0) return;

        for (int i = 0; i < pointGroups.size(); i++) {
            List<Point> points = pointGroups.get(i);
            String fileName = fileNames.get(i);

            System.out.println("\n--- Resultado para " + fileName + " ---");

            double[][] distanceMatrix = buildDistanceMatrix(points);

            int startCity = getStartCityIndex(scanner, points);
            applyAlgorithms(option, points, distanceMatrix, startCity, scanner);
        }
    }

    //qual index começar
    private int getStartCityIndex(Scanner scanner, List<Point> points) {
        if (useFixedIndex) return fixedIndex;

        int startCity;
        do {
            System.out.print("Indique o índice da cidade inicial (1 a " + points.size() + "): ");
            startCity = scanner.nextInt();
            if (startCity < 1 || startCity > points.size()) {
                System.out.println("Índice inválido.");
            }
        } while (startCity < 1 || startCity > points.size());
        return startCity;
    }

    //aplica o algoritmo q foi escolhido, mostra caminho e custo e decisao entre 2opt e 3opt
    private void applyAlgorithms(int option, List<Point> points, double[][] matrix, int startCity, Scanner scanner) {
        int[] path;
        double totalCost;

        switch (option) {
            case 1:
                path = runAndPrint("Nearest Neighbor", (m, p, s) -> new NearestNeighbor(m, p, s).getPath(), points, matrix, startCity);
                totalCost = calcPathCost(path, matrix);
                askAndApplyOpt(scanner, points, matrix, path, totalCost);
                break;
            case 2:
                path = runAndPrint("Cheapest Insertion", (m, p, s) -> new CheapestInsertion(m, p, s).getPath(), points, matrix, startCity);
                totalCost = calcPathCost(path, matrix);
                askAndApplyOpt(scanner, points, matrix, path, totalCost);
                break;
            case 3:
                path = runAndPrint("Nearest Insertion", (m, p, s) -> new NearestInsertion(m, p, s).getPath(), points, matrix, startCity);
                totalCost = calcPathCost(path, matrix);
                askAndApplyOpt(scanner, points, matrix, path, totalCost);
                break;
            default:
                System.out.println("Algoritmo inválido.");
        }
    }

    //recebe o caminho em array e calcula o custo
    private double calcPathCost(int[] path, double[][] matrix) {
        double cost = 0;
        for (int i = 0; i < path.length - 1; i++) {
            cost += matrix[path[i]][path[i + 1]];
        }
        cost += matrix[path[path.length - 1]][path[0]];
        return cost;
    }

    //aplicar algoritmo 2opt
    private void applyTwoOpt(List<Point> points, double[][] matrix, int[] path, double totalCost) {
        List<Integer> pathList = new ArrayList<>();
        for (int city : path) {
            pathList.add(city);
        }

        TwoOpt opt = new TwoOpt();
        List<Integer> optimizedPath = opt.twoOpt(matrix, pathList, totalCost);

        System.out.println("\nCaminho após 2-OPT:");
        for (int i = 0; i < optimizedPath.size(); i++) {
            int city = optimizedPath.get(i);
            System.out.print(points.get(city));
            if (i < optimizedPath.size() - 1) {
                System.out.print(" → ");
            }
        }

        System.out.println();
        //System.out.println(points.get(optimizedPath.get(0)));

        System.out.println("-> Custo total (2-OPT): " + opt.getTotalTraveledDistance());
    }

    //aplicar algoritmo 3opt
    private void applyThreeOpt(List<Point> points, double[][] matrix, int[] path, double totalCost) {
        List<Integer> pathList = new ArrayList<>();
        for (int city : path) {
            pathList.add(city);
        }

        ThreeOpt opt = new ThreeOpt();
        List<Integer> optimizedPath = opt.threeOpt(matrix, pathList, totalCost);

        System.out.println("\nCaminho após 3-OPT:");

        for (int i = 0; i < optimizedPath.size(); i++) {
            int city = optimizedPath.get(i);
            System.out.print(points.get(city));
            if (i < optimizedPath.size() - 1) {
                System.out.print(" → ");
            }
        }

        System.out.println();
        //System.out.println(points.get(optimizedPath.get(0)));

        System.out.println("-> Custo total (3-OPT): " + opt.getTotalTraveledDistance());
    }

    //menu de otimização
    private void askAndApplyOpt(Scanner scanner, List<Point> points, double[][] matrix, int[] path, double totalCost) {
        System.out.println("\n---------------------- MENU PARA OTIMIZAÇÃO DO CAMINHO ----------------------");
        System.out.println("1 - Aplicar 2-OPT");
        System.out.println("2 - Aplicar 3-OPT");
        System.out.println("0 - Nenhuma otimização");
        System.out.println("\n-----------------------------------------------------------------------------");

        System.out.print("Escolha a opção: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                applyTwoOpt(points, matrix, path, totalCost);
                break;
            case 2:
                applyThreeOpt(points, matrix, path, totalCost);
                break;
            case 0:
                System.out.println("Sem otimização aplicada.");
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    //mostrar caminho, custo total
    private double printPath(List<Point> points, int[] path, double[][] matrix) {
        double totalCost = 0;
        System.out.println("\n-----------------------------------------------------------------------------");
        for (int i = 0; i < path.length; i++) {
            Point p = points.get(path[i]);
            System.out.print(p);
            if (i < path.length - 1) {
                System.out.print(" → ");
                totalCost += matrix[path[i]][path[i + 1]];
            }
        }

        System.out.println();
        //System.out.println(points.get(path[0]));
        totalCost += matrix[path[path.length - 1]][path[0]];
        System.out.println("-> Custo total: " + totalCost);
        return totalCost;
    }

    //matriz das distâncias entre as cidades
    private double[][] buildDistanceMatrix(List<Point> points) {
        int n = points.size();
        double[][] matrix = new double[n][n];
        for (int i = 0; i < n; i++) {
            Point p1 = points.get(i);
            for (int j = 0; j < n; j++) {
                Point p2 = points.get(j);
                double dist = Math.sqrt(Math.pow(p1.getX() - p2.getX(), 2) + Math.pow(p1.getY() - p2.getY(), 2));
                matrix[i][j] = dist;
            }
        }
        return matrix;
    }


}
