package io;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileUtils {

    public static List<String> getTSPFilePaths(String directoryPath) {
        List<String> tspFiles = new ArrayList<>();
        File directory = new File(directoryPath);

        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".tsp"));

            if (files != null) {
                for (File file : files) {
                    tspFiles.add(file.getPath());
                }
            }
        } else {
            System.err.println("Pasta inválida: " + directoryPath);
        }

        return tspFiles;
    }
}
