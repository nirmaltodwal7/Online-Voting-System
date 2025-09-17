package com.voting.model;

import java.time.LocalDateTime;

/**
 * Election entity class representing an election in the voting system
 */
public class Election {
    private int electionId;
    private String electionName;
    private String description;
    private String position; // Position being elected for
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime registrationStartDate;
    private LocalDateTime registrationEndDate;
    private String status; // UPCOMING, ACTIVE, COMPLETED, CANCELLED
    private String location; // Geographic area for the election
    private int totalVoters;
    private int totalVotes;
    private boolean isPublic; // Public or private election
    private String createdBy; // Admin who created the election
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    // Default constructor
    public Election() {
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
        this.status = "UPCOMING";
        this.totalVoters = 0;
        this.totalVotes = 0;
        this.isPublic = true;
    }

    // Constructor with basic information
    public Election(String electionName, String description, String position,
                    LocalDateTime startDate, LocalDateTime endDate, String location) {
        this();
        this.electionName = electionName;
        this.description = description;
        this.position = position;
        this.startDate = startDate;
        this.endDate = endDate;
        this.location = location;
    }

    // Getters and Setters
    public int getElectionId() {
        return electionId;
    }

    public void setElectionId(int electionId) {
        this.electionId = electionId;
    }

    public String getElectionName() {
        return electionName;
    }

    public void setElectionName(String electionName) {
        this.electionName = electionName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getRegistrationStartDate() {
        return registrationStartDate;
    }

    public void setRegistrationStartDate(LocalDateTime registrationStartDate) {
        this.registrationStartDate = registrationStartDate;
    }

    public LocalDateTime getRegistrationEndDate() {
        return registrationEndDate;
    }

    public void setRegistrationEndDate(LocalDateTime registrationEndDate) {
        this.registrationEndDate = registrationEndDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedDate = LocalDateTime.now();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getTotalVoters() {
        return totalVoters;
    }

    public void setTotalVoters(int totalVoters) {
        this.totalVoters = totalVoters;
    }

    public int getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(int totalVotes) {
        this.totalVotes = totalVotes;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }

    public boolean isRegistrationOpen() {
        LocalDateTime now = LocalDateTime.now();
        return registrationStartDate != null && registrationEndDate != null &&
               now.isAfter(registrationStartDate) && now.isBefore(registrationEndDate);
    }

    public boolean isVotingOpen() {
        LocalDateTime now = LocalDateTime.now();
        return startDate != null && endDate != null &&
               now.isAfter(startDate) && now.isBefore(endDate);
    }

    public boolean isElectionCompleted() {
        return endDate != null && LocalDateTime.now().isAfter(endDate);
    }

    public double getVoterTurnout() {
        if (totalVoters == 0) return 0.0;
        return (double) totalVotes / totalVoters * 100;
    }

    @Override
    public String toString() {
        return "Election{" +
                "electionId=" + electionId +
                ", electionName='" + electionName + '\'' +
                ", position='" + position + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status='" + status + '\'' +
                ", location='" + location + '\'' +
                ", totalVoters=" + totalVoters +
                ", totalVotes=" + totalVotes +
                ", voterTurnout=" + String.format("%.1f", getVoterTurnout()) + "%" +
                '}';
    }
}
