package com.pms.utilities;

import com.pms.model.Task;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVExporter {
    public static void exportTasksToCSV(List<Task> tasks, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("TaskID,Title,Status\n"); // Header
            for (Task t : tasks) {
                // Adjust getter names if yours differ slightly
                writer.write(t.getTaskId() + "," + t.getTaskName() + "," + t.getStatus() + "\n");
            }
            System.out.println("Tasks exported successfully to " + fileName);
        } catch (IOException e) {
            System.out.println("Error writing CSV file: " + e.getMessage());
        }
    }
}