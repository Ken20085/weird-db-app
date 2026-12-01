package controller;

import dao.ExpenseDAO;
import dao.ItineraryDAO;
import dao.TravelerDAO;
import dao.TripDAO;
import model.*;
import view.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AppController {
    private static final String ADMIN_PASSWORD = "admin123";

    private final CliView view;
    private final TravelerDAO travelerDAO;

    private final TripController tripController;
    private final ExpensesController expensesController;
    private final ReportController reportController;

    public enum Role {
        TRAVELER, ADMIN
    }

    public AppController(
            CliView view,
            TripController tripController,
            ReportController reportController,
            ExpensesController expensesController,
            TravelerDAO travelerDAO) {
        this.view = view;
        this.travelerDAO = travelerDAO;
        this.tripController = tripController;
        this.reportController = reportController;
        this.expensesController = expensesController;
    }

    public void runProgram() throws SQLException {
        while (true) {
            Role role = login();
            if (role == null) {
                return;
            }

            boolean stayLoggedIn = true;
            while (stayLoggedIn) {
                int choice = selectMainMenu(role);
                switch (choice) {
                    case 0:
                        stayLoggedIn = false;
                        break;
                    case 1:
                        handleTravelers(role);
                        break;
                    case 2:
                        handleTrips(role);
                        break;
                    case 3:
                        tripController.handleTravelManagementMenu();
                        break;
                    case 4:
                        expensesController.handleExpensesMenu();
                        break;
                    case 5:
                        if (role == Role.ADMIN) {
                            view.showMessage("Authorized access.");
                            handleAdminOptions(role);
                        } else {
                            view.showMessage("Unauthorized access.");
                        }
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private Role login() {
        while (true) {
            view.showLoginMenu();
            int choice = view.readInt("Choose an option: ");

            if (choice == 0) {
                return null;
            }
            if (choice == 1) {
                return Role.TRAVELER;
            }
            if (choice == 2) {
                while (true) {
                    String password = view.readLine("Enter admin password (0 to go back): ");
                    if ("0".equals(password)) {
                        break;
                    }
                    if (ADMIN_PASSWORD.equals(password)) {
                        return Role.ADMIN;
                    }
                    view.showError("Incorrect password.");
                }
                continue;
            }

            view.showError("Choose 0, 1, or 2.");
        }
    }

    private int selectMainMenu(Role role) {
        view.showMainMenu(role);
        int maxOption = (role == Role.ADMIN) ? 5 : 4;
        int choice = view.readInt("Choose an option: ");
        if (choice < 0 || choice > maxOption) {
            view.showError("Choose 0 through " + maxOption + ".");
            return -1;
        }
        return choice;
    }

    private void handleTravelers(Role role) throws SQLException {
        view.printTravelerMenu(role);

        switch (view.readInt("Choose an option: ")) {
            case 1:
                handleAddTraveler();
                break;
            case 2:
                handleViewTravelers(role);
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

    private void handleAddTraveler() throws SQLException {
        view.printAddTravelerMenu();
        int choice = view.readInt("Choose an option: ");

        switch (choice) {
            case 1:
                Traveler traveler = new Traveler();
                traveler.setFirstName(view.readLine("Enter first name: "));
                traveler.setLastName(view.readLine("Enter last name: "));
                traveler.setContactNumber(view.readLine("Enter contact number: "));
                traveler.setEmail(view.readLine("Enter email: "));
                traveler.setEmergencyContactNumber(view.readLine("Enter emergency contact number: "));

                int generatedId = tripController.createTraveler(traveler);
                view.showMessage("Generated ID: " + generatedId + " for traveler: "
                        + traveler.getFirstName() + " " + traveler.getLastName());
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    private void handleViewTravelers(Role role) throws SQLException {
        view.printViewTravelersMenu();
        int choice = view.readInt("Choose an option: ");

        switch (choice) {
            case 1:
                if (role == Role.ADMIN) {
                    view.printTravelers(travelerDAO.findAll());
                } else {
                    int travelerId = view.readInt("Enter your traveler ID: ");
                    if (travelerDAO.findById(travelerId) == null) {
                        view.showError("Traveler ID " + travelerId + " was not found.");
                        return;
                    }
                    view.printTravelers(travelerDAO.findBySharedTrips(travelerId));
                }
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    private void handleUpdateTraveler() throws SQLException {
        view.printUpdateTravelerMenu();
        int choice = view.readInt("Choose an option: ");

        switch (choice) {
            case 1:
                int travelerId = view.readInt("Enter traveler ID to update: ");
                Traveler traveler = tripController.getTraveler(travelerId);
                if (traveler == null) {
                    view.showMessage("Traveler with ID " + travelerId + " not found.");
                    return;
                }

                traveler.setFirstName(view.readLine("Enter new first name: "));
                traveler.setLastName(view.readLine("Enter new last name: "));
                traveler.setContactNumber(view.readLine("Enter new contact number: "));
                traveler.setEmail(view.readLine("Enter new email: "));
                traveler.setEmergencyContactNumber(view.readLine("Enter new emergency contact number: "));

                if (tripController.updateTraveler(traveler)) {
                    view.showMessage("Traveler with ID " + travelerId + " updated successfully.");
                } else {
                    view.showMessage("Failed to update traveler with ID " + travelerId + ".");
                }
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    private void handleDeleteTraveler() throws SQLException {
        view.printDeleteTravelerMenu();
        int choice = view.readInt("Choose an option: ");

        switch (choice) {
            case 1:
                int travelerId = view.readInt("Enter traveler ID to delete: ");
                if (tripController.deleteTraveler(travelerId)) {
                    view.showMessage("Traveler with ID " + travelerId + " deleted successfully.");
                } else {
                    view.showMessage("Traveler with ID " + travelerId + " not found.");
                }
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    private void handleTrips(Role role) throws SQLException {
        view.printTripMenu(role);

        switch (view.readInt("Choose an option: ")) {
            case 1:
                handleViewTrips();
                break;
            case 2:
                handleViewTravelerTrips();
                break;
            case 3:
                handleAddTrips();
                break;
            case 4:
                handleDeleteTrips();
                break;
            case 5:
                handleViewTripById();
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    private void handleViewTrips() throws SQLException {
        view.printTrips(tripController.getAllTrips());
    }

    private void handleViewTravelerTrips() throws SQLException {
        int choice;
        do {
            int travelerId = view.readInt("Input Traveler ID: ");
            view.printTrips(tripController.getTripsByTraveler(travelerId));
            choice = view.readInt("Input again? (1/0): ");
        } while (choice == 1);
    }

    private void handleAddTrips() throws SQLException {
        int choice;
        try {
            do {
                Trip trip = new Trip();
                trip.setTitle(view.readLine("Title of Trip: "));
                trip.setDestination(view.readLine("Title of Destination: "));
                trip.setStartDate(view.readLocalDate("Enter Start Date: "));
                trip.setEndDate(view.readLocalDate("Enter End Date: "));
                trip.setAccommodation(view.readLine("Enter Accommodation: "));
                trip.setNumOfPax(view.readInt("Set Number of Pax: "));
                trip.setTravelerIds(readTravelerIds());

                tripController.createTrip(trip);
                choice = view.readInt("Input again? (1/0): ");
            } while (choice == 1);
        } catch (SQLException e) {
            view.showError("Error occurred while adding trip: " + e.getMessage());
        }
    }

    private List<Integer> readTravelerIds() throws SQLException {
        while (true) {
            String input = view.readLine("Enter traveler IDs separated by commas: ");
            List<Integer> travelerIds = new ArrayList<>();
            boolean valid = true;

            for (String value : input.split(",")) {
                try {
                    int travelerId = Integer.parseInt(value.trim());
                    if (travelerId <= 0) {
                        valid = false;
                        break;
                    }
                    if (!travelerIds.contains(travelerId)) {
                        travelerIds.add(travelerId);
                    }
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }

            if (valid && !travelerIds.isEmpty()) {
                for (int travelerId : travelerIds) {
                    if (travelerDAO.findById(travelerId) == null) {
                        view.showError("Traveler ID " + travelerId + " was not found.");
                        valid = false;
                        break;
                    }
                }
                if (valid) {
                    return travelerIds;
                }
            } else {
                view.showError("Enter one or more valid traveler IDs separated by commas.");
            }
        }
    }

    private void handleDeleteTrips() throws SQLException {
        int choice;
        do {
            int tripId = view.readInt("Input Trip ID: ");
            if (tripController.deleteTrip(tripId)) {
                view.showMessage("Deleted Trip ID: " + tripId);
            } else {
                view.showMessage("Invalid ID, did not delete anything.");
            }
            choice = view.readInt("Delete again? (1/0): ");
        } while (choice == 1);
    }

    private void handleViewTripById() throws SQLException {
        int choice;
        do {
            int tripId = view.readInt("Enter Trip ID: ");
            Trip trip = tripController.getTrip(tripId);
            if (trip == null) {
                view.showMessage("Trip not found.");
            } else {
                view.printTrip(trip);
            }
            choice = view.readInt("Find again? (1/0): ");
        } while (choice == 1);
    }

    // region Admin Functions
    private void handleAdminOptions(Role role) {
        if (role != Role.ADMIN) {
            view.showError("Unauthorized access.");
            return;
        }

        view.printAdminMenu();
        int choice = view.readInt("Choose an option: ");

        switch (choice) {
            case 1:
                // Sales report from reportController
                reportController.generateSalesReport();
                break;
            case 2:
                // Most popular tourist destinations from reportController
                reportController.generatePopularDestinationsReport();
                break;
            case 3:
                // Average Spending Report from reportController
                reportController.showAverageSpendingReport(role);
                break;
            case 4:
                // Peak period report from reportController
                reportController.showPeakPeriodReport();
                break;
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }
    // endregion
}
