
package com.bibliotheque.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe pour logger les activités de l'application
 * Enregistre les actions importantes dans un fichier log
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class Logger {

    private static final String LOG_FILE = "bibliotheque.log";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Niveaux de log
     */
    public enum LogLevel {
        INFO, WARNING, ERROR, DEBUG
    }

    /**
     * Enregistre un message de log
     *
     * @param level Le niveau de log
     * @param message Le message à logger
     */
    public static void log(LogLevel level, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logEntry = String.format("[%s] [%s] %s", timestamp, level, message);

        // Afficher dans la console
        if (level == LogLevel.ERROR) {
            System.err.println(logEntry);
        } else if (level == LogLevel.WARNING || level == LogLevel.INFO) {
            System.out.println(logEntry);
        }

        // Écrire dans le fichier (optionnel)
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.println(logEntry);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du log: " + e.getMessage());
        }
    }

    /**
     * Log une information
     */
    public static void info(String message) {
        log(LogLevel.INFO, message);
    }

    /**
     * Log un avertissement
     */
    public static void warning(String message) {
        log(LogLevel.WARNING, message);
    }

    /**
     * Log une erreur
     */
    public static void error(String message) {
        log(LogLevel.ERROR, message);
    }

    /**
     * Log une information de debug
     */
    public static void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    /**
     * Log une action utilisateur
     */
    public static void logAction(String action, String details) {
        info(String.format("ACTION: %s - %s", action, details));
    }
}