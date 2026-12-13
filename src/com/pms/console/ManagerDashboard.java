package com.pms.console;

import com.pms.model.Developer;

import com.pms.model.Manager;
import com.pms.model.Project;
import com.pms.model.Task;
import com.pms.service.ProjectService;
import com.pms.service.TaskService;
import com.pms.service.UserService;

import java.util.List;
import java.util.Scanner;
import com.pms.utilities.CSVExporter;
import com.pms.utilities.GenericPrinter;

/**
 * Console UI: ManagerDashboard
 * Demonstrates:
 * - Exact Manager Dashboard layout requested by user
 * - Role-Based Dashboard for Manager
 * - Console Menu Navigation & Input Validation (Unit 4)
 * - Service integration via JDBC (Unit 19, 20)
 */
public class ManagerDashboard {

    private final Manager manager;
    private final ProjectService projectService = new ProjectService();
    private final TaskService taskService = new TaskService();
    private final UserService userService = new UserService();
    private final Scanner scanner;

    public ManagerDashboard(Manager manager, Scanner scanner) {
        this.manager = manager;
        this.scanner = scanner;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n===== MANAGER DASHBOARD =====");
            System.out.println("1. View Projects");
            System.out.println("2. Create New Project");
            System.out.println("3. Add Team Member");
            System.out.println("4. Create & Assign Task");
            System.out.println("5. View All Tasks");
            System.out.println("6. Delete Project");
            System.out.println("7. Login Another User");
            System.out.println("8. View Filtered Tasks (Stream Report)");
            System.out.println("9. Export All Tasks to CSV");
            System.out.println("10. Logout");
            System.out.print("Enter your choice (1-10): ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    viewProjects();
                    break;
                case 2:
                    createNewProject();
                    break;
                case 3:
                    addTeamMember();
                    break;
                case 4:
                    createAndAssignTask();
                    break;
                case 5:
                    viewAllTasks();
                    break;
                case 6:
                    deleteProject();
                    break;
                case 7:
                    System.out.println("\n[INFO] Logging out. Returning to Login Portal...");
                    running = false;
                    break;
                case 8:
                    System.out.print("Enter status to filter (To Do / In Progress / Completed): ");
                    String status = scanner.nextLine().trim();
                    List<Task> allTasks = taskService.getAllTasks();
                    List<Task> filteredTasks = taskService.getTasksByStatus(allTasks, status);
                    GenericPrinter.printAll(filteredTasks, status + " Tasks");
                    break;
                case 9:
                    List<Task> tasksToExport = taskService.getAllTasks();
                    CSVExporter.exportTasksToCSV(tasksToExport, "tasks_report.csv");
                    break;
                case 10:
                    System.out.println("\nThank you for using Project Management System. Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("[ERROR] Invalid selection! Please enter a number between 1 and 10.");
            }
        }
    }

    // Option 1: View Projects
    private void viewProjects() {
        System.out.println("\n--- [All Projects] ---");
        List<Project> list = projectService.getAllProjects();

        if (list.isEmpty()) {
            System.out.println("No projects found in database.");
            return;
        }

        System.out.printf("%-12s | %-32s | %-12s | %-40s%n", "Project ID", "Project Name", "Manager ID", "Description");
        System.out.println("------------------------------------------------------------------------------------------------------");
        for (Project p : list) {
            System.out.printf("%-12d | %-32s | %-12d | %-40s%n",
                    p.getProjectId(), p.getProjectName(), p.getManagerId(), p.getDescription());
        }
    }

    // Option 2: Create New Project
    private void createNewProject() {
        System.out.println("\n--- [Create New Project] ---");
        System.out.print("Enter Project ID: ");
        int projectId = readInt();

        System.out.print("Enter Project Name: ");
        String projectName = scanner.nextLine().trim();

        System.out.print("Enter Project Description: ");
        String description = scanner.nextLine().trim();

        Project project = new Project(projectId, projectName, description, manager.getUserId());
        boolean created = projectService.createProject(project);

        if (created) {
            System.out.println("[SUCCESS] Project '" + projectName + "' (ID: " + projectId + ") created successfully in database!");
        } else {
            System.out.println("[ERROR] Failed to create project. A project with ID " + projectId + " already exists.");
        }
    }

    // Option 3: Add Team Member
    private void addTeamMember() {
        System.out.println("\n--- [Add Team Member] ---");

        List<Developer> allDevs = userService.getAllDevelopers();
        System.out.println("Available Developers in System:");
        for (Developer d : allDevs) {
            System.out.println("  - ID: " + d.getUserId() + " | Name: " + d.getName() + " (" + d.getUsername() + ")");
        }

        System.out.print("\nEnter Project ID: ");
        int projectId = readInt();

        System.out.print("Enter Developer User ID to add to team: ");
        int developerId = readInt();

        int result = projectService.addDeveloperToTeam(projectId, developerId);
        switch (result) {
            case 1:
                System.out.println("[SUCCESS] Developer (ID: " + developerId + ") successfully added to Project " + projectId + " team!");
                break;
            case 0:
                System.out.println("[ERROR] User ID " + developerId + " is not a valid Developer.");
                break;
            case -1:
                System.out.println("[WARNING] Developer " + developerId + " is ALREADY in the team of Project " + projectId + ".");
                break;
            case -2:
                System.out.println("[ERROR] Project with ID " + projectId + " does not exist.");
                break;
            default:
                System.out.println("[ERROR] Failed to add developer.");
        }
    }

    // Option 4: Create & Assign Task
    private void createAndAssignTask() {
        System.out.println("\n--- [Create & Assign Task] ---");
        System.out.print("Enter Project ID: ");
        int projectId = readInt();

        if (!projectService.projectExists(projectId)) {
            System.out.println("[ERROR] Project with ID " + projectId + " does not exist.");
            return;
        }

        List<Developer> team = projectService.getTeamMembers(projectId);
        if (team.isEmpty()) {
            System.out.println("[WARNING] Project " + projectId + " currently has no team members.");
            System.out.println("Please add developers using Option 3 (Add Team Member) first.");
            return;
        }

        System.out.println("Project Team Members (Eligible for assignment):");
        for (Developer d : team) {
            System.out.println("  - ID: " + d.getUserId() + " | Name: " + d.getName() + " (" + d.getUsername() + ")");
        }

        System.out.print("\nEnter Task ID: ");
        int taskId = readInt();

        System.out.print("Enter Task Name: ");
        String taskName = scanner.nextLine().trim();

        System.out.print("Enter Task Description: ");
        String description = scanner.nextLine().trim();

        System.out.print("Enter Developer ID to assign this task: ");
        int assignedTo = readInt();

        Task newTask = new Task(taskId, projectId, taskName, description, assignedTo, "To Do", 0);
        int result = taskService.createTask(newTask);

        switch (result) {
            case 1:
                System.out.println("[SUCCESS] Task " + taskId + " ('" + taskName + "') created and assigned to Developer " + assignedTo + "!");
                break;
            case 0:
                System.out.println("[ERROR] A task with ID " + taskId + " already exists.");
                break;
            case -1:
                System.out.println("[ERROR] Developer " + assignedTo + " does not belong to Project " + projectId + "'s team!");
                break;
            case -2:
                System.out.println("[ERROR] Project ID " + projectId + " not found.");
                break;
            default:
                System.out.println("[ERROR] Failed to create task.");
        }
    }

    // Option 5: View All Tasks
    private void viewAllTasks() {
        System.out.println("\n--- [View All Tasks] ---");
        List<Task> allTasks = taskService.getAllTasks();

        if (allTasks.isEmpty()) {
            System.out.println("No tasks found in database.");
            return;
        }

        System.out.printf("%-10s | %-12s | %-30s | %-14s | %-14s | %-10s%n",
                "Task ID", "Project ID", "Task Name", "Assigned To", "Status", "Progress");
        System.out.println("-------------------------------------------------------------------------------------------------");
        for (Task t : allTasks) {
            String devName = userService.getUserNameById(t.getAssignedTo());
            System.out.printf("%-10d | %-12d | %-30s | %-14s | %-14s | %-3d%%%n",
                    t.getTaskId(), t.getProjectId(), t.getTaskName(),
                    dFormat(t.getAssignedTo(), devName), t.getStatus(), t.getProgress());
        }
    }

    // Option 6: Delete Project
    private void deleteProject() {
        System.out.println("\n--- [Delete Project] ---");
        System.out.print("Enter Project ID to delete: ");
        int projectId = readInt();

        if (!projectService.projectExists(projectId)) {
            System.out.println("[ERROR] Project with ID " + projectId + " does not exist.");
            return;
        }

        System.out.print("Are you sure you want to delete Project " + projectId + " and all related tasks/requirements? (y/n): ");
        String confirm = scanner.nextLine().trim();

        if ("y".equalsIgnoreCase(confirm) || "yes".equalsIgnoreCase(confirm)) {
            boolean deleted = projectService.deleteProject(projectId);
            if (deleted) {
                System.out.println("[SUCCESS] Project " + projectId + " and all its dependencies deleted successfully (Transaction Committed)!");
            } else {
                System.out.println("[ERROR] Could not delete project.");
            }
        } else {
            System.out.println("[INFO] Project deletion cancelled.");
        }
    }

    private String dFormat(int id, String name) {
        return id + " (" + name + ")";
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
