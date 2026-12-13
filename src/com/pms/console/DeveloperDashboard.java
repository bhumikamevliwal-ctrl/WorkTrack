package com.pms.console;

import com.pms.model.Developer;
import com.pms.model.Task;
import com.pms.service.TaskService;

import java.util.List;
import java.util.Scanner;

/**
 * Console UI: DeveloperDashboard
 * Demonstrates:
 * - Role-Based Dashboard for Developer
 * - Task tracking, Status progression, Percentage updates
 * - Input validation & Console Formatting (Unit 2, 4)
 */
public class DeveloperDashboard {

    private final Developer developer;
    private final TaskService taskService = new TaskService();
    private final Scanner scanner;

    public DeveloperDashboard(Developer developer, Scanner scanner) {
        this.developer = developer;
        this.scanner = scanner;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=======================================================");
            System.out.println("                 DEVELOPER DASHBOARD                   ");
            System.out.println("=======================================================");
            System.out.println("Logged in as: " + developer.getName() + " (ID: " + developer.getUserId() + ")");
            System.out.println("1. View Assigned Tasks");
            System.out.println("2. View Task Details");
            System.out.println("3. Update Task Status");
            System.out.println("4. Update Task Progress Percentage");
            System.out.println("5. Logout");
            System.out.println("=======================================================");
            System.out.print("Enter your choice (1-5): ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    viewAssignedTasks();
                    break;
                case 2:
                    viewTaskDetails();
                    break;
                case 3:
                    updateTaskStatus();
                    break;
                case 4:
                    updateTaskProgress();
                    break;
                case 5:
                    System.out.println("[INFO] Logging out from Developer Dashboard...");
                    running = false;
                    break;
                default:
                    System.out.println("[ERROR] Invalid selection! Please enter a number between 1 and 5.");
            }
        }
    }

    private void viewAssignedTasks() {
        System.out.println("\n--- [My Assigned Tasks] ---");
        List<Task> myTasks = taskService.getTasksByDeveloper(developer.getUserId());

        if (myTasks.isEmpty()) {
            System.out.println("You have no tasks assigned currently.");
            return;
        }

        System.out.printf("%-10s | %-12s | %-30s | %-15s | %-10s%n",
                "Task ID", "Project ID", "Task Name", "Status", "Progress");
        System.out.println("----------------------------------------------------------------------------------");
        for (Task t : myTasks) {
            System.out.printf("%-10d | %-12d | %-30s | %-15s | %-3d%%%n",
                    t.getTaskId(), t.getProjectId(), t.getTaskName(), t.getStatus(), t.getProgress());
        }
    }

    private void viewTaskDetails() {
        System.out.println("\n--- [View Task Details] ---");
        System.out.print("Enter Task ID: ");
        int taskId = readInt();

        Task task = taskService.getTaskById(taskId);
        if (task == null) {
            System.out.println("[ERROR] Task with ID " + taskId + " not found.");
            return;
        }

        if (task.getAssignedTo() != developer.getUserId()) {
            System.out.println("[WARNING] Note: Task " + taskId + " is assigned to another developer (User ID: " + task.getAssignedTo() + ").");
        }

        System.out.println("\nTask Details:");
        System.out.println("  Task ID:          " + task.getTaskId());
        System.out.println("  Project ID:       " + task.getProjectId());
        System.out.println("  Task Name:        " + task.getTaskName());
        System.out.println("  Description:      " + task.getDescription());
        System.out.println("  Assigned To (ID): " + task.getAssignedTo());
        System.out.println("  Status:           " + task.getStatus());
        System.out.println("  Progress:         " + task.getProgress() + "%");
    }

    private void updateTaskStatus() {
        System.out.println("\n--- [Update Task Status] ---");
        System.out.print("Enter Task ID: ");
        int taskId = readInt();

        Task task = taskService.getTaskById(taskId);
        if (task == null) {
            System.out.println("[ERROR] Task with ID " + taskId + " not found.");
            return;
        }

        if (task.getAssignedTo() != developer.getUserId()) {
            System.out.println("[ERROR] You can only update tasks assigned to you!");
            return;
        }

        System.out.println("Current Status: " + task.getStatus());
        System.out.println("Select New Status:");
        System.out.println("1. To Do");
        System.out.println("2. In Progress");
        System.out.println("3. Completed");
        System.out.print("Enter choice (1-3): ");

        int statusChoice = readInt();
        String newStatus;
        switch (statusChoice) {
            case 1:
                newStatus = "To Do";
                break;
            case 2:
                newStatus = "In Progress";
                break;
            case 3:
                newStatus = "Completed";
                break;
            default:
                System.out.println("[ERROR] Invalid status choice.");
                return;
        }

        boolean updated = taskService.updateTaskStatus(taskId, newStatus);
        if (updated) {
            System.out.println("[SUCCESS] Task " + taskId + " status updated to '" + newStatus + "' in database!");
        } else {
            System.out.println("[ERROR] Failed to update task status.");
        }
    }

    private void updateTaskProgress() {
        System.out.println("\n--- [Update Task Progress Percentage] ---");
        System.out.print("Enter Task ID: ");
        int taskId = readInt();

        Task task = taskService.getTaskById(taskId);
        if (task == null) {
            System.out.println("[ERROR] Task with ID " + taskId + " not found.");
            return;
        }

        if (task.getAssignedTo() != developer.getUserId()) {
            System.out.println("[ERROR] You can only update progress on tasks assigned to you!");
            return;
        }

        System.out.println("Current Progress: " + task.getProgress() + "%");
        System.out.print("Enter New Progress Percentage (0 - 100): ");
        int progress = readInt();

        if (progress < 0 || progress > 100) {
            System.out.println("[ERROR] Progress must be between 0 and 100 percent.");
            return;
        }

        boolean updated = taskService.updateTaskProgress(taskId, progress);
        if (updated) {
            System.out.println("[SUCCESS] Task " + taskId + " progress updated to " + progress + "% in database!");
            if (progress == 100 && !"Completed".equalsIgnoreCase(task.getStatus())) {
                System.out.print("Progress is 100%. Would you like to mark status as 'Completed'? (y/n): ");
                String ans = scanner.nextLine().trim();
                if ("y".equalsIgnoreCase(ans) || "yes".equalsIgnoreCase(ans)) {
                    taskService.updateTaskStatus(taskId, "Completed");
                    System.out.println("[SUCCESS] Task status set to 'Completed'.");
                }
            }
        } else {
            System.out.println("[ERROR] Failed to update progress.");
        }
    }

    private int readInt() {
        while (true) {
            try {
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Invalid integer. Please enter a valid number: ");
            }
        }
    }
}
