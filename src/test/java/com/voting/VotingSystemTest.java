package com.voting;

import com.voting.database.DatabaseConnection;
import com.voting.database.DatabaseInitializer;
import com.voting.model.Voter;
import com.voting.service.VoterService;
import com.voting.service.VotingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Online Voting System
 */
public class VotingSystemTest {
    
    private VoterService voterService;
    private VotingService votingService;
    
    @BeforeEach
    public void setUp() {
        // Initialize database for each test
        DatabaseInitializer.initializeDatabase();
        voterService = new VoterService();
        votingService = new VotingService();
    }
    
    @Test
    public void testDatabaseConnection() {
        assertTrue(DatabaseConnection.testConnection(), "Database connection should be successful");
    }
    
    @Test
    public void testVoterRegistration() {
        Voter voter = new Voter();
        voter.setFirstName("Test");
        voter.setLastName("User");
        voter.setEmail("test@example.com");
        voter.setPhoneNumber("1234567890");
        voter.setDateOfBirth(LocalDate.of(1990, 1, 1));
        voter.setGender("Male");
        voter.setAddress("123 Test St");
        voter.setCity("Test City");
        voter.setState("Test State");
        voter.setZipCode("12345");
        voter.setVoterIdNumber("VOTER123");
        
        boolean result = voterService.registerVoter(voter, "TestPassword123");
        assertTrue(result, "Voter registration should be successful");
        assertTrue(voter.getVoterId() > 0, "Voter ID should be assigned");
    }
    
    @Test
    public void testVoterAuthentication() {
        // First register a voter
        Voter voter = new Voter();
        voter.setFirstName("Auth");
        voter.setLastName("Test");
        voter.setEmail("auth@example.com");
        voter.setPhoneNumber("1234567891");
        voter.setDateOfBirth(LocalDate.of(1985, 5, 15));
        voter.setGender("Female");
        voter.setAddress("456 Auth Ave");
        voter.setCity("Auth City");
        voter.setState("Auth State");
        voter.setZipCode("54321");
        voter.setVoterIdNumber("VOTER456");
        
        voterService.registerVoter(voter, "AuthPassword123");
        
        // Test authentication
        Voter authenticatedVoter = voterService.authenticateVoter("auth@example.com", "AuthPassword123");
        assertNotNull(authenticatedVoter, "Authentication should be successful");
        assertEquals("Auth", authenticatedVoter.getFirstName());
        assertEquals("Test", authenticatedVoter.getLastName());
    }
    
    @Test
    public void testInvalidAuthentication() {
        Voter authenticatedVoter = voterService.authenticateVoter("nonexistent@example.com", "wrongpassword");
        assertNull(authenticatedVoter, "Authentication should fail for invalid credentials");
    }
    
    @Test
    public void testGetActiveElections() {
        // This test will pass if there are active elections in the sample data
        var activeElections = votingService.getActiveElections();
        assertNotNull(activeElections, "Active elections list should not be null");
    }
    
    @Test
    public void testGetCompletedElections() {
        var completedElections = votingService.getCompletedElections();
        assertNotNull(completedElections, "Completed elections list should not be null");
    }
    
    @Test
    public void testVoterEligibility() {
        Voter eligibleVoter = new Voter();
        eligibleVoter.setDateOfBirth(LocalDate.of(1990, 1, 1)); // 34 years old
        
        Voter ineligibleVoter = new Voter();
        ineligibleVoter.setDateOfBirth(LocalDate.of(2010, 1, 1)); // 14 years old
        
        assertTrue(voterService.isEligibleToVote(eligibleVoter), "34-year-old should be eligible to vote");
        assertFalse(voterService.isEligibleToVote(ineligibleVoter), "14-year-old should not be eligible to vote");
    }
    
    @Test
    public void testEmailValidation() {
        Voter voter = new Voter();
        voter.setFirstName("Email");
        voter.setLastName("Test");
        voter.setEmail("invalid-email"); // Invalid email format
        voter.setPhoneNumber("1234567890");
        voter.setDateOfBirth(LocalDate.of(1990, 1, 1));
        voter.setGender("Male");
        voter.setAddress("123 Test St");
        voter.setCity("Test City");
        voter.setState("Test State");
        voter.setZipCode("12345");
        voter.setVoterIdNumber("VOTER789");
        
        boolean result = voterService.registerVoter(voter, "TestPassword123");
        assertFalse(result, "Registration should fail with invalid email");
    }
    
    @Test
    public void testPasswordValidation() {
        Voter voter = new Voter();
        voter.setFirstName("Password");
        voter.setLastName("Test");
        voter.setEmail("password@example.com");
        voter.setPhoneNumber("1234567890");
        voter.setDateOfBirth(LocalDate.of(1990, 1, 1));
        voter.setGender("Male");
        voter.setAddress("123 Test St");
        voter.setCity("Test City");
        voter.setState("Test State");
        voter.setZipCode("12345");
        voter.setVoterIdNumber("VOTER999");
        
        // Test weak password
        boolean result = voterService.registerVoter(voter, "weak");
        assertFalse(result, "Registration should fail with weak password");
    }
}
