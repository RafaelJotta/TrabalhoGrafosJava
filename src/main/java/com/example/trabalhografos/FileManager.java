package com.example.trabalhografos;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class FileManager {

    public ArrayList<String> stringReader(String path) {
        try (BufferedReader buffRead = new BufferedReader(new FileReader(path))) {
            ArrayList<String> text = new ArrayList<>();
            String line = buffRead.readLine();
            while (line != null) {
                text.add(line);
                line = buffRead.readLine();
            }
            return text;
        } catch (IOException e) {
            // Imprime o erro no console de forma simples
            e.printStackTrace();
            return null;
        }
    }
}