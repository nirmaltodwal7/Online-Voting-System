package com.voting.dao;

import com.voting.database.DatabaseConnection;
import com.voting.model.Candidate;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Candidate entity
 */
public class CandidateDAO {
    
    /**
     * Add a new candidate to the database
     */
    public boolean addCandidate(Candidate candidate) {
        String sql = "INSERT INTO candidates (first_name, last_name, email, phone_number, date_of_birth, gender, address, city, state, zip_code, party, position, biography, qualifications, manifesto, profile_image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, candidate.getFirstName());
            pstmt.setString(2, candidate.getLastName());
            pstmt.setString(3, candidate.getEmail());
            pstmt.setString(4, candidate.getPhoneNumber());
            pstmt.setDate(5, Date.valueOf(candidate.getDateOfBirth()));
            pstmt.setString(6, candidate.getGender());
            pstmt.setString(7, candidate.getAddress());
            pstmt.setString(8, candidate.getCity());
            pstmt.setString(9, candidate.getState());
            pstmt.setString(10, candidate.getZipCode());
            pstmt.setString(11, candidate.getParty());
            pstmt.setString(12, candidate.getPosition());
            pstmt.setString(13, candidate.getBiography());
            pstmt.setString(14, candidate.getQualifications());
            pstmt.setString(15, candidate.getManifesto());
            pstmt.setString(16, candidate.getProfileImageUrl());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        candidate.setCandidateId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding candidate: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get candidate by ID
     */
    public Candidate getCandidateById(int candidateId) {
        String sql = "SELECT * FROM candidates WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, candidateId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCandidate(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting candidate by ID: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get candidate by email
     */
    public Candidate getCandidateByEmail(String email) {
        String sql = "SELECT * FROM candidates WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCandidate(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting candidate by email: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all candidates
     */
    public List<Candidate> getAllCandidates() {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates ORDER BY registration_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                candidates.add(mapResultSetToCandidate(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all candidates: " + e.getMessage());
        }
        return candidates;
    }
    
    /**
     * Get approved candidates
     */
    public List<Candidate> getApprovedCandidates() {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE is_approved = TRUE AND is_active = TRUE ORDER BY registration_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                candidates.add(mapResultSetToCandidate(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting approved candidates: " + e.getMessage());
        }
        return candidates;
    }
    
    /**
     * Get candidates by position
     */
    public List<Candidate> getCandidatesByPosition(String position) {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE position = ? AND is_approved = TRUE AND is_active = TRUE ORDER BY registration_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, position);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                candidates.add(mapResultSetToCandidate(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting candidates by position: " + e.getMessage());
        }
        return candidates;
    }
    
    /**
     * Get candidates by party
     */
    public List<Candidate> getCandidatesByParty(String party) {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE party = ? AND is_approved = TRUE AND is_active = TRUE ORDER BY registration_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, party);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                candidates.add(mapResultSetToCandidate(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting candidates by party: " + e.getMessage());
        }
        return candidates;
    }
    
    /**
     * Update candidate information
     */
    public boolean updateCandidate(Candidate candidate) {
        String sql = "UPDATE candidates SET first_name = ?, last_name = ?, email = ?, phone_number = ?, date_of_birth = ?, gender = ?, address = ?, city = ?, state = ?, zip_code = ?, party = ?, position = ?, biography = ?, qualifications = ?, manifesto = ?, profile_image_url = ?, is_approved = ?, approval_status = ?, is_active = ? WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, candidate.getFirstName());
            pstmt.setString(2, candidate.getLastName());
            pstmt.setString(3, candidate.getEmail());
            pstmt.setString(4, candidate.getPhoneNumber());
            pstmt.setDate(5, Date.valueOf(candidate.getDateOfBirth()));
            pstmt.setString(6, candidate.getGender());
            pstmt.setString(7, candidate.getAddress());
            pstmt.setString(8, candidate.getCity());
            pstmt.setString(9, candidate.getState());
            pstmt.setString(10, candidate.getZipCode());
            pstmt.setString(11, candidate.getParty());
            pstmt.setString(12, candidate.getPosition());
            pstmt.setString(13, candidate.getBiography());
            pstmt.setString(14, candidate.getQualifications());
            pstmt.setString(15, candidate.getManifesto());
            pstmt.setString(16, candidate.getProfileImageUrl());
            pstmt.setBoolean(17, candidate.isApproved());
            pstmt.setString(18, candidate.getApprovalStatus());
            pstmt.setBoolean(19, candidate.isActive());
            pstmt.setInt(20, candidate.getCandidateId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating candidate: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Approve candidate
     */
    public boolean approveCandidate(int candidateId) {
        String sql = "UPDATE candidates SET is_approved = TRUE, approval_status = 'APPROVED' WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, candidateId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error approving candidate: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Reject candidate
     */
    public boolean rejectCandidate(int candidateId) {
        String sql = "UPDATE candidates SET is_approved = FALSE, approval_status = 'REJECTED' WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, candidateId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error rejecting candidate: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Delete candidate (soft delete)
     */
    public boolean deleteCandidate(int candidateId) {
        String sql = "UPDATE candidates SET is_active = FALSE WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, candidateId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting candidate: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Check if email exists
     */
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM candidates WHERE email = ?";
        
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
     * Map ResultSet to Candidate object
     */
    private Candidate mapResultSetToCandidate(ResultSet rs) throws SQLException {
        Candidate candidate = new Candidate();
        candidate.setCandidateId(rs.getInt("candidate_id"));
        candidate.setFirstName(rs.getString("first_name"));
        candidate.setLastName(rs.getString("last_name"));
        candidate.setEmail(rs.getString("email"));
        candidate.setPhoneNumber(rs.getString("phone_number"));
        candidate.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        candidate.setGender(rs.getString("gender"));
        candidate.setAddress(rs.getString("address"));
        candidate.setCity(rs.getString("city"));
        candidate.setState(rs.getString("state"));
        candidate.setZipCode(rs.getString("zip_code"));
        candidate.setParty(rs.getString("party"));
        candidate.setPosition(rs.getString("position"));
        candidate.setBiography(rs.getString("biography"));
        candidate.setQualifications(rs.getString("qualifications"));
        candidate.setManifesto(rs.getString("manifesto"));
        candidate.setProfileImageUrl(rs.getString("profile_image_url"));
        candidate.setRegistrationDate(rs.getTimestamp("registration_date").toLocalDateTime());
        candidate.setApproved(rs.getBoolean("is_approved"));
        candidate.setActive(rs.getBoolean("is_active"));
        candidate.setApprovalStatus(rs.getString("approval_status"));
        return candidate;
    }
}
