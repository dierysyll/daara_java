package sn.l2gl.baba.daara.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * UTIL — Ecriture d'un fichier CSV (UTF-8).
 * Appele par les controleurs, jamais par les vues.
 */
public class CsvExporter {

    private CsvExporter() {
        /* Classe utilitaire : ne pas instancier */
    }

    /**
     * Ecrit un fichier CSV : une ligne d'en-tete puis une ligne par enregistrement.
     *
     * @param fichier destination choisie par l'utilisateur (JFileChooser)
     * @param entetes noms des colonnes
     * @param lignes  valeurs, une ligne par enregistrement
     * @throws IOException si l'ecriture echoue
     */
    public static void exporter(File fichier, String[] entetes,
                                List<String[]> lignes) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(
                fichier.toPath(), StandardCharsets.UTF_8)) {
            w.write(String.join(",", entetes));
            w.newLine();
            for (String[] l : lignes) {
                w.write(String.join(",", l));
                w.newLine();
            }
        }
    }
}
