package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Trip {
    private int tripId;
    private List<Integer> travelerIds = new ArrayList<>();
    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private String accommodation;
    private int numOfPax;

    public Trip() {}

    public Trip(int tripId, List<Integer> travelerIds, String title, String destination,
                LocalDate startDate, LocalDate endDate, String accommodation, int numOfPax) {
        this.tripId = tripId;
        setTravelerIds(travelerIds);
        this.title = title;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.accommodation = accommodation;
        this.numOfPax = numOfPax;
    }

    public int getTripId() { return tripId; }
    public void setTripId(int tripId) { this.tripId = tripId; }
    public List<Integer> getTravelerIds() { return travelerIds; }
    public void setTravelerIds(List<Integer> travelerIds) {
        this.travelerIds = travelerIds != null ? new ArrayList<>(travelerIds) : new ArrayList<>();
    }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getAccommodation() { return accommodation; }
    public void setAccommodation(String accommodation) { this.accommodation = accommodation; }
    public int getNumOfPax() { return numOfPax; }
    public void setNumOfPax(int numOfPax) { this.numOfPax = numOfPax; }
}
