package com.voting.dao;

import com.voting.database.DatabaseConnection;
import com.voting.model.Voter;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Voter entity
 */
public class VoterDAO {
    
    /**
     * Add a new voter to the database
     */
    public boolean addVoter(Voter voter) {
        String sql = "INSERT INTO voters (first_name, last_name, email, phone_number, date_of_birth, gender, address, city, state, zip_code, voter_id_number, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, voter.getFirstName());
            pstmt.setString(2, voter.getLastName());
            pstmt.setString(3, voter.getEmail());
            pstmt.setString(4, voter.getPhoneNumber());
            pstmt.setDate(5, Date.valueOf(voter.getDateOfBirth()));
            pstmt.setString(6, voter.getGender());
            pstmt.setString(7, voter.getAddress());
            pstmt.setString(8, voter.getCity());
            pstmt.setString(9, voter.getState());
            pstmt.setString(10, voter.getZipCode());
            pstmt.setString(11, voter.getVoterIdNumber());
            pstmt.setString(12, voter.getPasswordHash());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        voter.setVoterId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding voter: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get voter by ID
     */
    public Voter getVoterById(int voterId) {
        String sql = "SELECT * FROM voters WHERE voter_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voterId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToVoter(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting voter by ID: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get voter by email
     */
    public Voter getVoterByEmail(String email) {
        String sql = "SELECT * FROM voters WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToVoter(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting voter by email: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get voter by voter ID number
     */
    public Voter getVoterByVoterIdNumber(String voterIdNumber) {
        String sql = "SELECT * FROM voters WHERE voter_id_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, voterIdNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToVoter(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting voter by voter ID number: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all voters
     */
    public List<Voter> getAllVoters() {
        List<Voter> voters = new ArrayList<>();
        String sql = "SELECT * FROM voters ORDER BY registration_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                voters.add(mapResultSetToVoter(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all voters: " + e.getMessage());
        }
        return voters;
    }
    
    /**
     * Get verified voters
     */
    public List<Voter> getVerifiedVoters() {
        List<Voter> voters = new ArrayList<>();
        String sql = "SELECT * FROM voters WHERE is_verified = TRUE AND is_active = TRUE ORDER BY registration_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                voters.add(mapResultSetToVoter(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting verified voters: " + e.getMessage());
        }
        return voters;
    }
    
    /**
     * Update voter information
     */
    public boolean updateVoter(Voter voter) {
        String sql = "UPDATE voters SET first_name = ?, last_name = ?, email = ?, phone_number = ?, date_of_birth = ?, gender = ?, address = ?, city = ?, state = ?, zip_code = ?, voter_id_number = ?, is_verified = ?, verification_status = ?, is_active = ? WHERE voter_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, voter.getFirstName());
            pstmt.setString(2, voter.getLastName());
            pstmt.setString(3, voter.getEmail());
            pstmt.setString(4, voter.getPhoneNumber());
            pstmt.setDate(5, Date.valueOf(voter.getDateOfBirth()));
            pstmt.setString(6, voter.getGender());
            pstmt.setString(7, voter.getAddress());
            pstmt.setString(8, voter.getCity());
            pstmt.setString(9, voter.getState());
            pstmt.setString(10, voter.getZipCode());
            pstmt.setString(11, voter.getVoterIdNumber());
            pstmt.setBoolean(12, voter.isVerified());
            pstmt.setString(13, voter.getVerificationStatus());
            pstmt.setBoolean(14, voter.isActive());
            pstmt.setInt(15, voter.getVoterId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating voter: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Update voter password
     */
    public boolean updateVoterPassword(int voterId, String newPasswordHash) {
        String sql = "UPDATE voters SET password_hash = ? WHERE voter_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, voterId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating voter password: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Verify voter
     */
    public boolean verifyVoter(int voterId) {
        String sql = "UPDATE voters SET is_verified = TRUE, verification_status = 'VERIFIED' WHERE voter_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voterId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error verifying voter: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Delete voter (soft delete)
     */
    public boolean deleteVoter(int voterId) {
        String sql = "UPDATE voters SET is_active = FALSE WHERE voter_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voterId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting voter: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Check if email exists
     */
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM voters WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Check if voter ID number exists
     */
    public boolean voterIdNumberExists(String voterIdNumber) {
        String sql = "SELECT COUNT(*) FROM voters WHERE voter_id_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, voterIdNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking voter ID number existence: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Map ResultSet to Voter object
     */
    private Voter mapResultSetToVoter(ResultSet rs) throws SQLException {
        Voter voter = new Voter();
        voter.setVoterId(rs.getInt("voter_id"));
        voter.setFirstName(rs.getString("first_name"));
        voter.setLastName(rs.getString("last_name"));
        voter.setEmail(rs.getString("email"));
        voter.setPhoneNumber(rs.getString("phone_number"));
        voter.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        voter.setGender(rs.getString("gender"));
        voter.setAddress(rs.getString("address"));
        voter.setCity(rs.getString("city"));
        voter.setState(rs.getString("state"));
        voter.setZipCode(rs.getString("zip_code"));
        voter.setVoterIdNumber(rs.getString("voter_id_number"));
        voter.setPasswordHash(rs.getString("password_hash"));
        voter.setRegistrationDate(rs.getTimestamp("registration_date").toLocalDateTime());
        voter.setVerified(rs.getBoolean("is_verified"));
        voter.setActive(rs.getBoolean("is_active"));
        voter.setVerificationStatus(rs.getString("verification_status"));
        return voter;
    }
}
