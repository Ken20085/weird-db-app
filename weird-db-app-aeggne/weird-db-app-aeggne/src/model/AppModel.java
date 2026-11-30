package model;

import controller.AppController.Role;
import dao.TravelerDAO;
import dao.TripDAO;
import view.CliView;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

public class AppModel {

    Scanner scanner;
    TravelerDAO travelerDAO = new TravelerDAO();
    CliView view = new CliView();
    TripDAO tripDAO = new TripDAO();

    public AppModel() {
        this.scanner = new Scanner(System.in);
    }

    // region traveler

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

    // end region traveler

    // region trip
    public void handleTrips(Role role) throws SQLException
    {
        view.printTripMenu(role);

        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                handleViewTrips();
                break;
            case 2:
                handleViewTravelerTrips();
                break;
            case 3:
                handleAddTrip();
                break;
            case 4:
                handleDeleteTrip();
                break;
            case 5:
                handleViewTripById();
                break;
            /*case 5:
                AddUserToTrip();
                break;
            case 6: RemoveUserToTrip();
                break;*/
            case 0:
                return;
            default:
                view.showError("Invalid option. Please try again.");
        }
    }

    public void handleViewTrips()
    {
        try{
            view.printTrips(tripDAO.findAll());
        }
        catch(SQLException e)
        {
            System.out.println("Error retrieving trips: " + e.getMessage());
        }
        
    }

    public void handleViewTravelerTrips()
    {

        int choice;

        do
        {

            int id = view.readInt("Input Traveller ID:  ");
            System.out.println(id);

            try {
                view.printTrips(tripDAO.findByTravelerId(id));
            }
            catch(SQLException e)
            {
                System.out.println("Error printing trips: " + e.getMessage());
            }

            choice = view.readInt("Input again? (1/0): ");
        } while (choice == 1);
    }

    public void handleAddTrip()
    {
        int choice, generatedID = -1;
        int id;

        do
        {
            //public Trip(int tripId, int travelerId, String title, String destination,
                //LocalDate startDate, LocalDate endDate, String accommodation, int numOfPax)
            Trip trip = new Trip();
            trip.setTitle(view.readLine("Title of Trip: "));
            trip.setDestination(view.readLine("Title of Destination: "));
            trip.setStartDate(view.readLocalDate("Enter Start Date: "));
            trip.setEndDate(view.readLocalDate("Enter End Date: "));
            trip.setAccommodation(view.readLine("Enter Accommodation: "));
            trip.setNumOfPax(view.readInt("Set Number of Pax: "));

            id = view.readInt("Enter Traveller ID: ");

            try
            {
                travelerDAO.findById(id);
            }
            catch(SQLException e)
            {
                System.out.println("Error adding traveller ID: " + e.getMessage());
            }

            trip.setTravelerId(id);

            try
            {
                generatedID = tripDAO.insert(trip);
            }
            catch(SQLException e)
            {
                System.out.println("Error adding generated ID: " + e.getMessage());
            }

            choice = view.readInt("Input again? (1/0): ");

        } while (choice == 1);
    }

    public void handleDeleteTrip()
    {
        int choice, id;
        boolean valid = true;

        do
        {
            id = view.readInt("Input Trip ID: ");

            try
            {
                valid = tripDAO.delete(id);
            }
            catch (SQLException e)
            {
                System.out.println("Error deleting trip: " + e.getMessage());
            }

            if (!valid)
                System.out.println("Invalid ID, did not delete anything. ");
            else System.out.println("Deleted Trip ID: " + id);

            choice = view.readInt("Delete again? (1/0): ");

        } while (choice == 1);
    }

    public void handleViewTripById()
    {

        int choice, id;
        Trip tr = null;
        do
        {
            id = view.readInt("Enter Trip ID: ");

            try{

                tr = tripDAO.findById(id);

            }catch (SQLException e)
            {
                System.out.println("Error deleting trip: " + e.getMessage());
            }

            if (tr == null)
                System.out.println("Trip not found.");
            else
                view.printTrip(tr);

            choice = view.readInt("Find again? (1/0): ");

        } while (choice == 1);
    }

    /*
    public void AddUserToTrip()
    {
        int choice, travId, tripID;
        Traveler t = null;
        Trip tr = null;
        Trip tr_new;

        do
        {
            travId = view.readInt("Enter Traveller ID: ");

            try
            {
                t = travelerDAO.findById(travId);
            }
            catch (SQLException e)
            {
                System.out.println("Error adding user to trip: " + e.getMessage());
            }

            tripID = view.readInt("Enter Trip ID: ");

            try
            {
                tr = tripDAO.findById(tripID);
            }
            catch (SQLException e)
            {
                System.out.println("Error finding trip: " + e.getMessage());
            }

            if (tr == null)
            {
                System.out.println("Invalid Trip ID. ");
            }
            else
            {
                if (t == null)
                    System.out.println("Invalid ID, did not add anything. ");
                else {

                    try { 
                        tr_new = tr;
                        tr_new.setTravelerId(travId);
                        tr_new.setTripId(tripID);
                        tripDAO.insertWithId(tr);

                    } catch (SQLException e) {
                        System.out.println("Error inserting " + e.getMessage());
                    }

                    System.out.println("Added User ID: " + travId);
                }
                
            };

            choice = view.readInt("Add again? (1/0): ");

        } while (choice == 1);
    }

    public void RemoveUserToTrip()
    {

    }*/

    private String takeStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
