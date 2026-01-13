package model;

public class Train {
    private String trainId;
    private String name;
    private String from;
    private String to;
    private String departureTime;

    public Train() {}

    public Train(String trainId, String name, String from, String to, String departureTime) {
        this.trainId = trainId;
        this.name = name;
        this.from = from;
        this.to = to;
        this.departureTime = departureTime;
    }

    // Getters and Setters
    public String getTrainId() { return trainId; }
    public void setTrainId(String trainId) { this.trainId = trainId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
}