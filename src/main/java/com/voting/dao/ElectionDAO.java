package com.voting.dao;

import com.voting.database.DatabaseConnection;
import com.voting.model.Election;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Election entity
 */
public class ElectionDAO {
    
    /**
     * Add a new election to the database
     */
    public boolean addElection(Election election) {
        String sql = "INSERT INTO elections (election_name, description, position, start_date, end_date, registration_start_date, registration_end_date, status, location, total_voters, is_public, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, election.getElectionName());
            pstmt.setString(2, election.getDescription());
            pstmt.setString(3, election.getPosition());
            pstmt.setTimestamp(4, Timestamp.valueOf(election.getStartDate()));
            pstmt.setTimestamp(5, Timestamp.valueOf(election.getEndDate()));
            pstmt.setTimestamp(6, election.getRegistrationStartDate() != null ? Timestamp.valueOf(election.getRegistrationStartDate()) : null);
            pstmt.setTimestamp(7, election.getRegistrationEndDate() != null ? Timestamp.valueOf(election.getRegistrationEndDate()) : null);
            pstmt.setString(8, election.getStatus());
            pstmt.setString(9, election.getLocation());
            pstmt.setInt(10, election.getTotalVoters());
            pstmt.setBoolean(11, election.isPublic());
            pstmt.setString(12, election.getCreatedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        election.setElectionId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding election: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get election by ID
     */
    public Election getElectionById(int electionId) {
        String sql = "SELECT * FROM elections WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToElection(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting election by ID: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all elections
     */
    public List<Election> getAllElections() {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM elections ORDER BY created_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                elections.add(mapResultSetToElection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all elections: " + e.getMessage());
        }
        return elections;
    }
    
    /**
     * Get active elections
     */
    public List<Election> getActiveElections() {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM elections WHERE status = 'ACTIVE' ORDER BY start_date ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                elections.add(mapResultSetToElection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting active elections: " + e.getMessage());
        }
        return elections;
    }
    
    /**
     * Get upcoming elections
     */
    public List<Election> getUpcomingElections() {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM elections WHERE status = 'UPCOMING' ORDER BY start_date ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                elections.add(mapResultSetToElection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting upcoming elections: " + e.getMessage());
        }
        return elections;
    }
    
    /**
     * Get completed elections
     */
    public List<Election> getCompletedElections() {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM elections WHERE status = 'COMPLETED' ORDER BY end_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                elections.add(mapResultSetToElection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting completed elections: " + e.getMessage());
        }
        return elections;
    }
    
    /**
     * Get elections by position
     */
    public List<Election> getElectionsByPosition(String position) {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM elections WHERE position = ? ORDER BY start_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, position);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                elections.add(mapResultSetToElection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting elections by position: " + e.getMessage());
        }
        return elections;
    }
    
    /**
     * Get elections by location
     */
    public List<Election> getElectionsByLocation(String location) {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM elections WHERE location = ? ORDER BY start_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, location);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                elections.add(mapResultSetToElection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting elections by location: " + e.getMessage());
        }
        return elections;
    }
    
    /**
     * Update election information
     */
    public boolean updateElection(Election election) {
        String sql = "UPDATE elections SET election_name = ?, description = ?, position = ?, start_date = ?, end_date = ?, registration_start_date = ?, registration_end_date = ?, status = ?, location = ?, total_voters = ?, total_votes = ?, is_public = ?, updated_date = CURRENT_TIMESTAMP WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, election.getElectionName());
            pstmt.setString(2, election.getDescription());
            pstmt.setString(3, election.getPosition());
            pstmt.setTimestamp(4, Timestamp.valueOf(election.getStartDate()));
            pstmt.setTimestamp(5, Timestamp.valueOf(election.getEndDate()));
            pstmt.setTimestamp(6, election.getRegistrationStartDate() != null ? Timestamp.valueOf(election.getRegistrationStartDate()) : null);
            pstmt.setTimestamp(7, election.getRegistrationEndDate() != null ? Timestamp.valueOf(election.getRegistrationEndDate()) : null);
            pstmt.setString(8, election.getStatus());
            pstmt.setString(9, election.getLocation());
            pstmt.setInt(10, election.getTotalVoters());
            pstmt.setInt(11, election.getTotalVotes());
            pstmt.setBoolean(12, election.isPublic());
            pstmt.setInt(13, election.getElectionId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating election: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Update election status
     */
    public boolean updateElectionStatus(int electionId, String status) {
        String sql = "UPDATE elections SET status = ?, updated_date = CURRENT_TIMESTAMP WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, electionId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating election status: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Update election vote count
     */
    public boolean updateElectionVoteCount(int electionId, int totalVotes) {
        String sql = "UPDATE elections SET total_votes = ?, updated_date = CURRENT_TIMESTAMP WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, totalVotes);
            pstmt.setInt(2, electionId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating election vote count: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Update election voter count
     */
    public boolean updateElectionVoterCount(int electionId, int totalVoters) {
        String sql = "UPDATE elections SET total_voters = ?, updated_date = CURRENT_TIMESTAMP WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, totalVoters);
            pstmt.setInt(2, electionId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating election voter count: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Delete election
     */
    public boolean deleteElection(int electionId) {
        String sql = "DELETE FROM elections WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, electionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting election: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Map ResultSet to Election object
     */
    private Election mapResultSetToElection(ResultSet rs) throws SQLException {
        Election election = new Election();
        election.setElectionId(rs.getInt("election_id"));
        election.setElectionName(rs.getString("election_name"));
        election.setDescription(rs.getString("description"));
        election.setPosition(rs.getString("position"));
        election.setStartDate(rs.getTimestamp("start_date").toLocalDateTime());
        election.setEndDate(rs.getTimestamp("end_date").toLocalDateTime());
        
        Timestamp regStart = rs.getTimestamp("registration_start_date");
        if (regStart != null) {
            election.setRegistrationStartDate(regStart.toLocalDateTime());
        }
        
        Timestamp regEnd = rs.getTimestamp("registration_end_date");
        if (regEnd != null) {
            election.setRegistrationEndDate(regEnd.toLocalDateTime());
        }
        
        election.setStatus(rs.getString("status"));
        election.setLocation(rs.getString("location"));
        election.setTotalVoters(rs.getInt("total_voters"));
        election.setTotalVotes(rs.getInt("total_votes"));
        election.setPublic(rs.getBoolean("is_public"));
        election.setCreatedBy(rs.getString("created_by"));
        election.setCreatedDate(rs.getTimestamp("created_date").toLocalDateTime());
        election.setUpdatedDate(rs.getTimestamp("updated_date").toLocalDateTime());
        return election;
    }
}
