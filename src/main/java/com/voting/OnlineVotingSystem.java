package com.voting;

import com.voting.database.DatabaseConnection;
import com.voting.database.DatabaseInitializer;
import com.voting.model.*;
import com.voting.service.VoterService;
import com.voting.service.VotingService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for the Online Voting System
 */
public class OnlineVotingSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static VoterService voterService = new VoterService();
    private static VotingService votingService = new VotingService();
    private static Voter currentVoter = null;
    
    public static void main(String[] args) {
        System.out.println("=== Welcome to Online Voting System ===");
        
        // Initialize database
        initializeDatabase();
        
        // Main application loop
        while (true) {
            if (currentVoter == null) {
                showMainMenu();
            } else {
                showVoterMenu();
            }
        }
    }
    
    /**
     * Initialize database
     */
    private static void initializeDatabase() {
        try {
            DatabaseInitializer.initializeDatabase();
            System.out.println("Database initialized successfully!");
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Show main menu for unauthenticated users
     */
    private static void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Register as Voter");
        System.out.println("2. Login as Voter");
        System.out.println("3. View Active Elections");
        System.out.println("4. View Election Results");
        System.out.println("5. Exit");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                registerVoter();
                break;
            case 2:
                loginVoter();
                break;
            case 3:
                viewActiveElections();
                break;
            case 4:
                viewElectionResults();
                break;
            case 5:
                System.out.println("Thank you for using Online Voting System!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    /**
     * Show voter menu for authenticated users
     */
    private static void showVoterMenu() {
        System.out.println("\n=== Voter Menu ===");
        System.out.println("Welcome, " + currentVoter.getFullName() + "!");
        System.out.println("1. Cast Vote");
        System.out.println("2. View My Vote History");
        System.out.println("3. View Active Elections");
        System.out.println("4. View Election Results");
        System.out.println("5. Update Profile");
        System.out.println("6. Change Password");
        System.out.println("7. Logout");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                castVote();
                break;
            case 2:
                viewVoteHistory();
                break;
            case 3:
                viewActiveElections();
                break;
            case 4:
                viewElectionResults();
                break;
            case 5:
                updateProfile();
                break;
            case 6:
                changePassword();
                break;
            case 7:
                currentVoter = null;
                System.out.println("Logged out successfully!");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    /**
     * Register a new voter
     */
    private static void registerVoter() {
        System.out.println("\n=== Voter Registration ===");
        
        Voter voter = new Voter();
        
        System.out.print("First Name: ");
        voter.setFirstName(scanner.nextLine().trim());
        
        System.out.print("Last Name: ");
        voter.setLastName(scanner.nextLine().trim());
        
        System.out.print("Email: ");
        voter.setEmail(scanner.nextLine().trim());
        
        System.out.print("Phone Number (10 digits): ");
        voter.setPhoneNumber(scanner.nextLine().trim());
        
        System.out.print("Date of Birth (YYYY-MM-DD): ");
        String dobStr = scanner.nextLine().trim();
        try {
            voter.setDateOfBirth(LocalDate.parse(dobStr));
        } catch (Exception e) {
            System.out.println("Invalid date format. Registration cancelled.");
            return;
        }
        
        System.out.print("Gender (Male/Female/Other): ");
        voter.setGender(scanner.nextLine().trim());
        
        System.out.print("Address: ");
        voter.setAddress(scanner.nextLine().trim());
        
        System.out.print("City: ");
        voter.setCity(scanner.nextLine().trim());
        
        System.out.print("State: ");
        voter.setState(scanner.nextLine().trim());
        
        System.out.print("Zip Code: ");
        voter.setZipCode(scanner.nextLine().trim());
        
        System.out.print("Voter ID Number: ");
        voter.setVoterIdNumber(scanner.nextLine().trim());
        
        System.out.print("Password (min 8 chars, 1 uppercase, 1 lowercase, 1 digit): ");
        String password = scanner.nextLine();
        
        if (voterService.registerVoter(voter, password)) {
            System.out.println("Registration successful! Your account is pending verification.");
        } else {
            System.out.println("Registration failed. Please check your information and try again.");
        }
    }
    
    /**
     * Login as voter
     */
    private static void loginVoter() {
        System.out.println("\n=== Voter Login ===");
        
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        Voter voter = voterService.authenticateVoter(email, password);
        
        if (voter != null) {
            if (voter.isVerified()) {
                currentVoter = voter;
                System.out.println("Login successful!");
            } else {
                System.out.println("Your account is not verified yet. Please contact the administrator.");
            }
        } else {
            System.out.println("Invalid email or password.");
        }
    }
    
    /**
     * Cast a vote
     */
    private static void castVote() {
        System.out.println("\n=== Cast Vote ===");
        
        List<Election> activeElections = votingService.getActiveElections();
        
        if (activeElections.isEmpty()) {
            System.out.println("No active elections available.");
            return;
        }
        
        System.out.println("Active Elections:");
        for (int i = 0; i < activeElections.size(); i++) {
            Election election = activeElections.get(i);
            System.out.println((i + 1) + ". " + election.getElectionName() + " - " + election.getPosition());
        }
        
        System.out.print("Select election (number): ");
        int electionChoice = getIntInput() - 1;
        
        if (electionChoice < 0 || electionChoice >= activeElections.size()) {
            System.out.println("Invalid election choice.");
            return;
        }
        
        Election selectedElection = activeElections.get(electionChoice);
        
        // Check if voter can vote in this election
        if (!votingService.canVoteInElection(currentVoter.getVoterId(), selectedElection.getElectionId())) {
            System.out.println("You cannot vote in this election. You may have already voted or the election is not active.");
            return;
        }
        
        // Get candidates for this election
        List<Candidate> candidates = votingService.getCandidatesForElection(selectedElection.getElectionId());
        
        if (candidates.isEmpty()) {
            System.out.println("No candidates available for this election.");
            return;
        }
        
        System.out.println("\nCandidates for " + selectedElection.getPosition() + ":");
        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            System.out.println((i + 1) + ". " + candidate.getFullName() + " (" + candidate.getParty() + ")");
        }
        
        System.out.print("Select candidate (number): ");
        int candidateChoice = getIntInput() - 1;
        
        if (candidateChoice < 0 || candidateChoice >= candidates.size()) {
            System.out.println("Invalid candidate choice.");
            return;
        }
        
        Candidate selectedCandidate = candidates.get(candidateChoice);
        
        // Confirm vote
        System.out.println("\nConfirm your vote:");
        System.out.println("Election: " + selectedElection.getElectionName());
        System.out.println("Position: " + selectedElection.getPosition());
        System.out.println("Candidate: " + selectedCandidate.getFullName() + " (" + selectedCandidate.getParty() + ")");
        System.out.print("Confirm vote? (yes/no): ");
        
        String confirmation = scanner.nextLine().trim().toLowerCase();
        
        if ("yes".equals(confirmation) || "y".equals(confirmation)) {
            // Simulate IP address and user agent
            String ipAddress = "127.0.0.1";
            String userAgent = "OnlineVotingSystem/1.0";
            
            if (votingService.castVote(currentVoter.getVoterId(), selectedCandidate.getCandidateId(), 
                                     selectedElection.getElectionId(), ipAddress, userAgent)) {
                System.out.println("Vote cast successfully!");
            } else {
                System.out.println("Failed to cast vote. Please try again.");
            }
        } else {
            System.out.println("Vote cancelled.");
        }
    }
    
    /**
     * View vote history
     */
    private static void viewVoteHistory() {
        System.out.println("\n=== My Vote History ===");
        
        List<Vote> voteHistory = votingService.getVoterVoteHistory(currentVoter.getVoterId());
        
        if (voteHistory.isEmpty()) {
            System.out.println("You have not cast any votes yet.");
            return;
        }
        
        for (Vote vote : voteHistory) {
            System.out.println("Vote ID: " + vote.getVoteId());
            System.out.println("Election ID: " + vote.getElectionId());
            System.out.println("Candidate ID: " + vote.getCandidateId());
            System.out.println("Vote Date: " + vote.getVoteTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("Status: " + vote.getVerificationStatus());
            System.out.println("---");
        }
    }
    
    /**
     * View active elections
     */
    private static void viewActiveElections() {
        System.out.println("\n=== Active Elections ===");
        
        List<Election> activeElections = votingService.getActiveElections();
        
        if (activeElections.isEmpty()) {
            System.out.println("No active elections at the moment.");
            return;
        }
        
        for (Election election : activeElections) {
            System.out.println("Election ID: " + election.getElectionId());
            System.out.println("Name: " + election.getElectionName());
            System.out.println("Position: " + election.getPosition());
            System.out.println("Location: " + election.getLocation());
            System.out.println("Start Date: " + election.getStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("End Date: " + election.getEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("Status: " + election.getStatus());
            System.out.println("---");
        }
    }
    
    /**
     * View election results
     */
    private static void viewElectionResults() {
        System.out.println("\n=== Election Results ===");
        
        List<Election> completedElections = votingService.getCompletedElections();
        
        if (completedElections.isEmpty()) {
            System.out.println("No completed elections available.");
            return;
        }
        
        System.out.println("Completed Elections:");
        for (int i = 0; i < completedElections.size(); i++) {
            Election election = completedElections.get(i);
            System.out.println((i + 1) + ". " + election.getElectionName() + " - " + election.getPosition());
        }
        
        System.out.print("Select election to view results (number): ");
        int choice = getIntInput() - 1;
        
        if (choice < 0 || choice >= completedElections.size()) {
            System.out.println("Invalid choice.");
            return;
        }
        
        Election selectedElection = completedElections.get(choice);
        List<Object[]> results = votingService.getElectionResults(selectedElection.getElectionId());
        
        System.out.println("\nResults for " + selectedElection.getElectionName() + ":");
        System.out.println("Position: " + selectedElection.getPosition());
        System.out.println("---");
        
        for (Object[] result : results) {
            System.out.println("Candidate: " + result[1] + " " + result[2]);
            System.out.println("Party: " + result[3]);
            System.out.println("Votes: " + result[4]);
            System.out.println("---");
        }
        
        // Show election statistics
        VotingService.ElectionStatistics stats = votingService.getElectionStatistics(selectedElection.getElectionId());
        if (stats != null) {
            System.out.println(stats);
        }
    }
    
    /**
     * Update voter profile
     */
    private static void updateProfile() {
        System.out.println("\n=== Update Profile ===");
        
        System.out.println("Current Information:");
        System.out.println("Name: " + currentVoter.getFullName());
        System.out.println("Email: " + currentVoter.getEmail());
        System.out.println("Phone: " + currentVoter.getPhoneNumber());
        System.out.println("Address: " + currentVoter.getFullAddress());
        
        System.out.println("\nEnter new information (press Enter to keep current value):");
        
        System.out.print("First Name [" + currentVoter.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();
        if (!firstName.isEmpty()) {
            currentVoter.setFirstName(firstName);
        }
        
        System.out.print("Last Name [" + currentVoter.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();
        if (!lastName.isEmpty()) {
            currentVoter.setLastName(lastName);
        }
        
        System.out.print("Phone Number [" + currentVoter.getPhoneNumber() + "]: ");
        String phoneNumber = scanner.nextLine().trim();
        if (!phoneNumber.isEmpty()) {
            currentVoter.setPhoneNumber(phoneNumber);
        }
        
        System.out.print("Address [" + currentVoter.getAddress() + "]: ");
        String address = scanner.nextLine().trim();
        if (!address.isEmpty()) {
            currentVoter.setAddress(address);
        }
        
        System.out.print("City [" + currentVoter.getCity() + "]: ");
        String city = scanner.nextLine().trim();
        if (!city.isEmpty()) {
            currentVoter.setCity(city);
        }
        
        System.out.print("State [" + currentVoter.getState() + "]: ");
        String state = scanner.nextLine().trim();
        if (!state.isEmpty()) {
            currentVoter.setState(state);
        }
        
        System.out.print("Zip Code [" + currentVoter.getZipCode() + "]: ");
        String zipCode = scanner.nextLine().trim();
        if (!zipCode.isEmpty()) {
            currentVoter.setZipCode(zipCode);
        }
        
        if (voterService.updateVoter(currentVoter)) {
            System.out.println("Profile updated successfully!");
        } else {
            System.out.println("Failed to update profile. Please check your information.");
        }
    }
    
    /**
     * Change password
     */
    private static void changePassword() {
        System.out.println("\n=== Change Password ===");
        
        System.out.print("Current Password: ");
        String currentPassword = scanner.nextLine();
        
        System.out.print("New Password: ");
        String newPassword = scanner.nextLine();
        
        System.out.print("Confirm New Password: ");
        String confirmPassword = scanner.nextLine();
        
        if (!newPassword.equals(confirmPassword)) {
            System.out.println("New passwords do not match.");
            return;
        }
        
        if (voterService.changePassword(currentVoter.getVoterId(), currentPassword, newPassword)) {
            System.out.println("Password changed successfully!");
        } else {
            System.out.println("Failed to change password. Please check your current password.");
        }
    }
    
    /**
     * Get integer input from user
     */
    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
