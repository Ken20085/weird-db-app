package model;

import controller.AppController.Role;
import dao.TravelerDAO;
import view.CliView;

import java.sql.SQLException;
import java.util.Scanner;

public class AppModel {

    Scanner scanner;
    TravelerDAO travelerDAO = new TravelerDAO();
    CliView view = new CliView();

    public AppModel() {
        this.scanner = new Scanner(System.in);
    }

    public void handleTravelers(Role role) throws SQLException {
        view.printTravelerMenu(role);

        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                handleAddTravelers();
                break;
            case 2:
                handleViewTravelers();
                break;
            case 3:
                handleUpdateTraveler();
                break;
            case 4:
                handleDeleteTraveler();
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    public void handleAddTravelers() throws SQLException {
        System.out.println("-- Add new traveler? (1/0)  --");
        int generatedID = 0;
        switch (scanner.nextInt()) {
            case 1:
                scanner.nextLine();
                Traveler traveler = new Traveler();
                traveler.setFirstName(takeStringInput("Enter first name: "));
                traveler.setLastName(takeStringInput("Enter last name: "));
                traveler.setContactNumber(takeStringInput("Enter contact number: "));
                traveler.setEmail(takeStringInput("Enter email: "));
                traveler.setEmergencyContactNumber(takeStringInput("Enter emergency contact number: "));
                generatedID = travelerDAO.insert(traveler);
                System.out.println("Generated ID: " + generatedID + " for traveler: " + traveler.getFirstName() + " " + traveler.getLastName());
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    public void handleViewTravelers() throws SQLException {
        System.out.println("-- View travelers? (1/0)  --");
        switch (scanner.nextInt()) {
            case 1:
                scanner.nextLine();
                System.out.println("All travelers:");
                for (Traveler traveler : travelerDAO.findAll()) {
                    System.out.println(traveler);
                }
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    public void handleUpdateTraveler() throws SQLException {
        System.out.println("-- Update traveler? (1/0)  --");
        switch (scanner.nextInt()) {
            case 1:
                scanner.nextLine();
                int travelerId = Integer.parseInt(takeStringInput("Enter traveler ID to update: "));
                Traveler travelerToUpdate = travelerDAO.findById(travelerId);
                if (travelerToUpdate != null) {
                    travelerToUpdate.setFirstName(takeStringInput("Enter new first name: "));
                    travelerToUpdate.setLastName(takeStringInput("Enter new last name: "));
                    travelerToUpdate.setContactNumber(takeStringInput("Enter new contact number: "));
                    travelerToUpdate.setEmail(takeStringInput("Enter new email: "));
                    travelerToUpdate.setEmergencyContactNumber(takeStringInput("Enter new emergency contact number: "));
                    boolean updated = travelerDAO.update(travelerToUpdate);
                    if (updated) {
                        System.out.println("Traveler with ID " + travelerId + " updated successfully.");
                    } else {
                        System.out.println("Failed to update traveler with ID " + travelerId + ".");
                    }
                } else {
                    System.out.println("Traveler with ID " + travelerId + " not found.");
                }
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    public void handleDeleteTraveler() throws SQLException {
        System.out.println("-- Delete traveler? (1/0)  --");
        switch (scanner.nextInt()) {
            case 1:
                scanner.nextLine();
                int travelerId = Integer.parseInt(takeStringInput("Enter traveler ID to delete: "));
                boolean deleted = travelerDAO.delete(travelerId);
                if (deleted) {
                    System.out.println("Traveler with ID " + travelerId + " deleted successfully.");
                } else {
                    System.out.println("Traveler with ID " + travelerId + " not found.");
                }
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private String takeStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
