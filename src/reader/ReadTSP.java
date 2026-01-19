package reader;

import model.Point;

import java.io.*;
import java.util.*;

public class ReadTSP {

    public List<Point> readFile(String path) {
        List<Point> points = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean readCoordinates = false;

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if (line.equals("NODE_COORD_SECTION")) {
                    readCoordinates = true;
                    continue;
                }

                if (line.equals("EOF")) {
                    break;
                }

                if (readCoordinates && !line.isEmpty()) {
                    String[] parts = line.split("\\s+");
                    int id = Integer.parseInt(parts[0]);
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);
                    points.add(new Point(id, x, y));
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o ficheiro: " + e.getMessage());
        }

        return points;
    }

    public void displayPoints(List<Point> points, String fileName) {
        System.out.println("Pontos do ficheiro: " + fileName);
        points.forEach(System.out::println);
    }

}
