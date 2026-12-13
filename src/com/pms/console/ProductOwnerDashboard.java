package com.pms.console;

import com.pms.model.ProductOwner;
import com.pms.model.Requirement;
import com.pms.service.ProjectService;
import com.pms.service.RequirementService;

import java.util.List;
import java.util.Scanner;

/**
 * Console UI: ProductOwnerDashboard
 * Demonstrates:
 * - Role-Based Dashboard for Product Owner
 * - Managing Requirements, Priorities, Acceptance Criteria
 * - Input Validation & Console Formatting (Unit 2, 4)
 */
public class ProductOwnerDashboard {

    private final ProductOwner productOwner;
    private final RequirementService requirementService = new RequirementService();
    private final ProjectService projectService = new ProjectService();
    private final Scanner scanner;

    public ProductOwnerDashboard(ProductOwner productOwner, Scanner scanner) {
        this.productOwner = productOwner;
        this.scanner = scanner;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=======================================================");
            System.out.println("              PRODUCT OWNER DASHBOARD                  ");
            System.out.println("=======================================================");
            System.out.println("Logged in as: " + productOwner.getName() + " (ID: " + productOwner.getUserId() + ")");
            System.out.println("1. View Project Requirements");
            System.out.println("2. Add New Requirement");
            System.out.println("3. Update Requirement (Title & Description)");
            System.out.println("4. Set Requirement Priority");
            System.out.println("5. Add / Update Acceptance Criteria");
            System.out.println("6. Delete Requirement");
            System.out.println("7. Logout");
            System.out.println("=======================================================");
            System.out.print("Enter your choice (1-7): ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    viewRequirements();
                    break;
                case 2:
                    addRequirement();
                    break;
                case 3:
                    updateRequirement();
                    break;
                case 4:
                    setPriority();
                    break;
                case 5:
                    updateAcceptanceCriteria();
                    break;
                case 6:
                    deleteRequirement();
                    break;
                case 7:
                    System.out.println("[INFO] Logging out from Product Owner Dashboard...");
                    running = false;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice! Please select 1 through 7.");
            }
        }
    }

    private void viewRequirements() {
        System.out.println("\n--- [View Project Requirements] ---");
        System.out.print("Enter Project ID: ");
        int projectId = readInt();

        if (!projectService.projectExists(projectId)) {
            System.out.println("[ERROR] Project with ID " + projectId + " does not exist.");
            return;
        }

        List<Requirement> reqs = requirementService.getRequirementsByProject(projectId);
        if (reqs.isEmpty()) {
            System.out.println("No requirements recorded for Project " + projectId + ".");
            return;
        }

        System.out.printf("%-10s | %-24s | %-10s | %-35s | %-30s%n",
                "Req ID", "Title", "Priority", "Acceptance Criteria", "Description");
        System.out.println("------------------------------------------------------------------------------------------------------------------");
        for (Requirement r : reqs) {
            System.out.printf("%-10d | %-24s | %-10s | %-35s | %-30s%n",
                    r.getRequirementId(), r.getTitle(), r.getPriority(), r.getAcceptanceCriteria(), r.getDescription());
        }
    }

    private void addRequirement() {
        System.out.println("\n--- [Add New Requirement] ---");
        System.out.print("Enter Project ID: ");
        int projectId = readInt();

        if (!projectService.projectExists(projectId)) {
            System.out.println("[ERROR] Project with ID " + projectId + " does not exist.");
            return;
        }

        System.out.print("Enter New Requirement ID: ");
        int reqId = readInt();

        System.out.print("Enter Requirement Title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter Description: ");
        String description = scanner.nextLine().trim();

        System.out.print("Enter Priority (High / Medium / Low): ");
        String priority = scanner.nextLine().trim();

        System.out.print("Enter Acceptance Criteria: ");
        String criteria = scanner.nextLine().trim();

        Requirement req = new Requirement(reqId, projectId, title, description, priority, criteria);
        int result = requirementService.addRequirement(req);

        if (result == 1) {
            System.out.println("[SUCCESS] Requirement " + reqId + " added successfully to Project " + projectId + " in database!");
        } else if (result == 0) {
            System.out.println("[ERROR] A requirement with ID " + reqId + " already exists.");
        } else {
            System.out.println("[ERROR] Failed to add requirement.");
        }
    }

    private void updateRequirement() {
        System.out.println("\n--- [Update Requirement Title & Description] ---");
        System.out.print("Enter Requirement ID to update: ");
        int reqId = readInt();

        Requirement existing = requirementService.getRequirementById(reqId);
        if (existing == null) {
            System.out.println("[ERROR] Requirement with ID " + reqId + " not found.");
            return;
        }

        System.out.println("Current Title: " + existing.getTitle());
        System.out.print("Enter New Title: ");
        String newTitle = scanner.nextLine().trim();

        System.out.println("Current Description: " + existing.getDescription());
        System.out.print("Enter New Description: ");
        String newDesc = scanner.nextLine().trim();

        boolean updated = requirementService.updateRequirement(reqId, newTitle, newDesc);
        if (updated) {
            System.out.println("[SUCCESS] Requirement " + reqId + " updated successfully!");
        } else {
            System.out.println("[ERROR] Update failed.");
        }
    }

    private void setPriority() {
        System.out.println("\n--- [Set Requirement Priority] ---");
        System.out.print("Enter Requirement ID: ");
        int reqId = readInt();

        Requirement existing = requirementService.getRequirementById(reqId);
        if (existing == null) {
            System.out.println("[ERROR] Requirement with ID " + reqId + " not found.");
            return;
        }

        System.out.println("Current Priority: " + existing.getPriority());
        System.out.print("Enter New Priority (High / Medium / Low): ");
        String priority = scanner.nextLine().trim();

        boolean updated = requirementService.updatePriority(reqId, priority);
        if (updated) {
            System.out.println("[SUCCESS] Priority for Requirement " + reqId + " updated to '" + priority + "'!");
        } else {
            System.out.println("[ERROR] Failed to update priority.");
        }
    }

    private void updateAcceptanceCriteria() {
        System.out.println("\n--- [Add / Update Acceptance Criteria] ---");
        System.out.print("Enter Requirement ID: ");
        int reqId = readInt();

        Requirement existing = requirementService.getRequirementById(reqId);
        if (existing == null) {
            System.out.println("[ERROR] Requirement with ID " + reqId + " not found.");
            return;
        }

        System.out.println("Current Acceptance Criteria: " + existing.getAcceptanceCriteria());
        System.out.print("Enter New Acceptance Criteria: ");
        String criteria = scanner.nextLine().trim();

        boolean updated = requirementService.updateAcceptanceCriteria(reqId, criteria);
        if (updated) {
            System.out.println("[SUCCESS] Acceptance criteria updated for Requirement " + reqId + "!");
        } else {
            System.out.println("[ERROR] Failed to update criteria.");
        }
    }

    private void deleteRequirement() {
        System.out.println("\n--- [Delete Requirement] ---");
        System.out.print("Enter Requirement ID to delete: ");
        int reqId = readInt();

        Requirement existing = requirementService.getRequirementById(reqId);
        if (existing == null) {
            System.out.println("[ERROR] Requirement with ID " + reqId + " not found.");
            return;
        }

        System.out.print("Are you sure you want to delete Requirement " + reqId + " ('" + existing.getTitle() + "')? (y/n): ");
        String confirm = scanner.nextLine().trim();

        if ("y".equalsIgnoreCase(confirm) || "yes".equalsIgnoreCase(confirm)) {
            boolean deleted = requirementService.deleteRequirement(reqId);
            if (deleted) {
                System.out.println("[SUCCESS] Requirement " + reqId + " deleted successfully from database!");
            } else {
                System.out.println("[ERROR] Failed to delete requirement.");
            }
        } else {
            System.out.println("[INFO] Deletion cancelled.");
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
