package model;

import java.math.BigDecimal;
import java.time.LocalTime;

public class ItineraryItem {
    private int itineraryId;
    private int tripId;
    private int day;
    private LocalTime startTime;
    private LocalTime endTime;
    private String activityName;
    private String activityType;
    private String location;
    private BigDecimal cost;
    private String description;

    public ItineraryItem() {}

    public ItineraryItem(int itineraryId, int tripId, int day, LocalTime startTime, LocalTime endTime,
                         String activityName, String activityType, String location,
                         BigDecimal cost, String description) {
        this.itineraryId = itineraryId;
        this.tripId = tripId;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.activityName = activityName;
        this.activityType = activityType;
        this.location = location;
        this.cost = cost;
        this.description = description;
    }

    public int getItineraryId() { return itineraryId; }
    public void setItineraryId(int itineraryId) { this.itineraryId = itineraryId; }
    public int getTripId() { return tripId; }
    public void setTripId(int tripId) { this.tripId = tripId; }
    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }
    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
