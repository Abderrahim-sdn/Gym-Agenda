package Model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private String title;
    private LocalDate date;
    private String hour;
    private String responsible;
    private String description;
    private List<String> participants;
    private boolean notificationSent;

    public Event(String title, LocalDate date, String hour, String responsible) {
        this.title = title;
        this.date = date;
        this.hour = hour;
        this.responsible = responsible;
        this.description = "";
        this.participants = new ArrayList<>();
        this.notificationSent = false;
    }

    public Event(String title, LocalDate date, String hour, String responsible,
                 String description, List<String> participants) {
        this.title = title;
        this.date = date;
        this.hour = hour;
        this.responsible = responsible;
        this.description = description != null ? description : "";
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
        this.notificationSent = false;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getHour() { return hour; }
    public void setHour(String hour) { this.hour = hour; }

    public String getResponsible() { return responsible; }
    public void setResponsible(String responsible) { this.responsible = responsible; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getParticipants() { return new ArrayList<>(participants); }
    public void setParticipants(List<String> participants) {
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
    }

    public void addParticipant(String participant) {
        if (participant != null && !participant.trim().isEmpty() && !participants.contains(participant)) {
            participants.add(participant);
        }
    }

    public void removeParticipant(String participant) {
        participants.remove(participant);
    }

    public boolean isNotificationSent() { return notificationSent; }
    public void setNotificationSent(boolean notificationSent) {
        this.notificationSent = notificationSent;
    }

    @Override
    public String toString() {
        return title + " (" + date + ") - " + responsible;
    }
}