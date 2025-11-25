import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LogAnalyzer {

    public static void main(String[] args) {
        String logFile = "C:\\Users\\sahaa\\OneDrive\\Desktop\\LogDebugger\\LogFiles\\log1.txt";
        Map<String, Integer> levelCount = new HashMap<>();
        Map<LocalDate, Integer> logsPerDay = new HashMap<>();
        List<String> errorReasons = new ArrayList<>();
        boolean deadlockDetected = false;
        int errorCount = 0;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try (BufferedReader br = Files.newBufferedReader(Paths.get(logFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(" ", 5); // Ensure we capture full message
                if (parts.length < 3) continue;

                String dateStr = parts[0];
                String level = parts[2];
                String message = (parts.length >= 5) ? parts[4] : "";

                levelCount.put(level, levelCount.getOrDefault(level, 0) + 1);
                if ("ERROR".equalsIgnoreCase(level)) {
                    errorCount++;
                    errorReasons.add(message);

                    // Check if deadlock is mentioned in the message (case-insensitive)
                    if (message.toLowerCase().contains("deadlock")) {
                        deadlockDetected = true;
                    }
                }

                try {
                    LocalDate date = LocalDate.parse(dateStr, formatter);
                    logsPerDay.put(date, logsPerDay.getOrDefault(date, 0) + 1);
                } catch (Exception e) {
                    System.err.println("Invalid date format in line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
            return;
        }

        System.out.println("========== LOG SUMMARY ==========\n");
        if (deadlockDetected) {
            System.out.println("⚠️  DEADLOCK DETECTED in logs!\n");
        }
        System.out.println("Total ERROR entries: " + errorCount);
        if (errorCount > 0) {
            System.out.println("\nError Reasons:");
            for (String reason : errorReasons) {
                System.out.println(" - " + reason);
            }
        } else {
            System.out.println("No errors found.");
        }
        System.out.println("\nLog Level Counts:");
        levelCount.forEach((level, count) -> System.out.println(level + ": " + count));
        System.out.println("\nLog Entries Per Day:");
        logsPerDay.forEach((date, count) -> System.out.println(date + ": " + count));
    }
}
