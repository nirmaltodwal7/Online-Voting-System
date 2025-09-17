package com.voting.service;

import com.voting.dao.VoterDAO;
import com.voting.model.Voter;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service class for Voter business logic
 */
public class VoterService {
    private VoterDAO voterDAO;
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );
    
    // Phone number validation pattern
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");
    
    public VoterService() {
        this.voterDAO = new VoterDAO();
    }
    
    /**
     * Register a new voter
     */
    public boolean registerVoter(Voter voter, String password) {
        // Validate voter data
        if (!validateVoterData(voter)) {
            return false;
        }
        
        // Check if email already exists
        if (voterDAO.emailExists(voter.getEmail())) {
            System.err.println("Email already exists: " + voter.getEmail());
            return false;
        }
        
        // Check if voter ID number already exists
        if (voterDAO.voterIdNumberExists(voter.getVoterIdNumber())) {
            System.err.println("Voter ID number already exists: " + voter.getVoterIdNumber());
            return false;
        }
        
        // Hash password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        voter.setPasswordHash(hashedPassword);
        
        // Add voter to database
        return voterDAO.addVoter(voter);
    }
    
    /**
     * Authenticate voter login
     */
    public Voter authenticateVoter(String email, String password) {
        Voter voter = voterDAO.getVoterByEmail(email);
        
        if (voter != null && voter.isActive() && BCrypt.checkpw(password, voter.getPasswordHash())) {
            return voter;
        }
        
        return null;
    }
    
    /**
     * Get voter by ID
     */
    public Voter getVoterById(int voterId) {
        return voterDAO.getVoterById(voterId);
    }
    
    /**
     * Get voter by email
     */
    public Voter getVoterByEmail(String email) {
        return voterDAO.getVoterByEmail(email);
    }
    
    /**
     * Get all voters
     */
    public List<Voter> getAllVoters() {
        return voterDAO.getAllVoters();
    }
    
    /**
     * Get verified voters
     */
    public List<Voter> getVerifiedVoters() {
        return voterDAO.getVerifiedVoters();
    }
    
    /**
     * Update voter information
     */
    public boolean updateVoter(Voter voter) {
        if (!validateVoterData(voter)) {
            return false;
        }
        
        return voterDAO.updateVoter(voter);
    }
    
    /**
     * Change voter password
     */
    public boolean changePassword(int voterId, String oldPassword, String newPassword) {
        Voter voter = voterDAO.getVoterById(voterId);
        
        if (voter == null || !BCrypt.checkpw(oldPassword, voter.getPasswordHash())) {
            return false;
        }
        
        if (!validatePassword(newPassword)) {
            return false;
        }
        
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        return voterDAO.updateVoterPassword(voterId, hashedPassword);
    }
    
    /**
     * Verify voter
     */
    public boolean verifyVoter(int voterId) {
        return voterDAO.verifyVoter(voterId);
    }
    
    /**
     * Delete voter (soft delete)
     */
    public boolean deleteVoter(int voterId) {
        return voterDAO.deleteVoter(voterId);
    }
    
    /**
     * Check if voter is eligible to vote (age >= 18)
     */
    public boolean isEligibleToVote(Voter voter) {
        return voter.getAge() >= 18;
    }
    
    /**
     * Check if voter is verified
     */
    public boolean isVoterVerified(Voter voter) {
        return voter.isVerified() && "VERIFIED".equals(voter.getVerificationStatus());
    }
    
    /**
     * Validate voter data
     */
    private boolean validateVoterData(Voter voter) {
        if (voter == null) {
            System.err.println("Voter cannot be null");
            return false;
        }
        
        if (voter.getFirstName() == null || voter.getFirstName().trim().isEmpty()) {
            System.err.println("First name is required");
            return false;
        }
        
        if (voter.getLastName() == null || voter.getLastName().trim().isEmpty()) {
            System.err.println("Last name is required");
            return false;
        }
        
        if (voter.getEmail() == null || !EMAIL_PATTERN.matcher(voter.getEmail()).matches()) {
            System.err.println("Valid email is required");
            return false;
        }
        
        if (voter.getPhoneNumber() != null && !PHONE_PATTERN.matcher(voter.getPhoneNumber()).matches()) {
            System.err.println("Phone number must be 10 digits");
            return false;
        }
        
        if (voter.getDateOfBirth() == null) {
            System.err.println("Date of birth is required");
            return false;
        }
        
        if (voter.getDateOfBirth().isAfter(LocalDate.now())) {
            System.err.println("Date of birth cannot be in the future");
            return false;
        }
        
        if (voter.getVoterIdNumber() == null || voter.getVoterIdNumber().trim().isEmpty()) {
            System.err.println("Voter ID number is required");
            return false;
        }
        
        if (voter.getAddress() == null || voter.getAddress().trim().isEmpty()) {
            System.err.println("Address is required");
            return false;
        }
        
        if (voter.getCity() == null || voter.getCity().trim().isEmpty()) {
            System.err.println("City is required");
            return false;
        }
        
        if (voter.getState() == null || voter.getState().trim().isEmpty()) {
            System.err.println("State is required");
            return false;
        }
        
        if (voter.getZipCode() == null || voter.getZipCode().trim().isEmpty()) {
            System.err.println("Zip code is required");
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate password
     */
    private boolean validatePassword(String password) {
        if (password == null || password.length() < 8) {
            System.err.println("Password must be at least 8 characters long");
            return false;
        }
        
        // Check for at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) {
            System.err.println("Password must contain at least one uppercase letter");
            return false;
        }
        
        // Check for at least one lowercase letter
        if (!password.matches(".*[a-z].*")) {
            System.err.println("Password must contain at least one lowercase letter");
            return false;
        }
        
        // Check for at least one digit
        if (!password.matches(".*\\d.*")) {
            System.err.println("Password must contain at least one digit");
            return false;
        }
        
        return true;
    }
}
