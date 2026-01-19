package menus;

import io.FileUtils;
import model.Point;
import reader.ReadTSP;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainMenu {
    private final ReadTSP tspReader;
    private final AlgorithmMenu algorithmMenu;

    public MainMenu() {
        this.tspReader = new ReadTSP();
        this.algorithmMenu = new AlgorithmMenu();
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        int option;

        do {
            System.out.println("\n------------------------------- MENU PRINCIPAL -------------------------------");
            System.out.println("1 - Ler um ficheiro específico");
            System.out.println("2 - Ler todos os ficheiros da pasta (índice(cidade) 1 default, sem melhoramento)");
            System.out.println("3 - Ler todos os ficheiros da pasta (índice(cidade) 1 default)");
            System.out.println("4 - Ler todos os ficheiros e aplicar (índice(cidade) 1 default + 2-OPT)");
            System.out.println("5 - Ler todos os ficheiros e aplicar (índice(cidade) 1 default + 3-OPT)");
            System.out.println("0 - Sair");
            System.out.println("\n------------------------------------------------------------------------------");
            System.out.print("Escolha a opção: ");

            option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1:
                    readSpecificFile(scanner);
                    break;
                case 2:
                    processAllFiles(false, false, false);
                    break;
                case 3:
                    processAllFiles(true, false, false);
                    break;
                case 4:
                    processAllFiles(true, true, false);
                    break;
                case 5:
                    processAllFiles(true, false, true);
                    break;

                case 0:
                    System.out.println("A sair...");
                    break;
                default:
                    System.out.println("Opção inválida!");
            }

        } while (option != 0);
    }

    private void readSpecificFile(Scanner scanner) {
        boolean fileIsValid = false;
        while (!fileIsValid) {
            System.out.print("Nome do ficheiro (sem extensão): ");
            String filenameWithoutExtension = scanner.nextLine().trim();
            String fullPath = "src/Files/" + filenameWithoutExtension + ".tsp";

            List<Point> points = tspReader.readFile(fullPath);
            if (points.isEmpty()) {
                System.out.println("Erro: ficheiro não encontrado. Tente novamente.");
            } else {
                List<List<Point>> pointGroupList = new ArrayList<>();
                pointGroupList.add(points);
                List<String> fileNameList = new ArrayList<>();
                fileNameList.add(filenameWithoutExtension + ".tsp");

                algorithmMenu.run(pointGroupList, fileNameList);
                fileIsValid = true;
            }
        }
    }

    private void processAllFiles(boolean useFixedStartIndex, boolean applyTwoOpt, boolean applyThreeOpt) {
        List<String> filePaths = FileUtils.getTSPFilePaths("src/Files");
        List<List<Point>> allPointGroups = new ArrayList<>();
        List<String> fileNames = new ArrayList<>();

        for (String filePath : filePaths) {
            String fileName = new File(filePath).getName();
            List<Point> points = tspReader.readFile(filePath);
            if (!points.isEmpty()) {
                allPointGroups.add(points);
                fileNames.add(fileName);
            }
        }

        // depois de ler e processar todos os ficheiros da pasta files aqui decide o que fazer com eles

        if (useFixedStartIndex && applyThreeOpt) {
            algorithmMenu.runWithFixedStartIndexAndThreeOpt(allPointGroups, fileNames, 1);
        } else if (useFixedStartIndex && applyTwoOpt) {
            algorithmMenu.runWithFixedStartIndexAndTwoOpt(allPointGroups, fileNames, 1);
        } else if (useFixedStartIndex) {
            algorithmMenu.runWithFixedStartIndex(allPointGroups, fileNames, 1);
        } else {
            algorithmMenu.runWithFixedStartIndexNoOpt(allPointGroups, fileNames, 1);
        }
    }
}
