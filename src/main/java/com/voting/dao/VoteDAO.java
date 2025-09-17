package com.voting.dao;

import com.voting.database.DatabaseConnection;
import com.voting.model.Vote;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Vote entity
 */
public class VoteDAO {
    
    /**
     * Add a new vote to the database
     */
    public boolean addVote(Vote vote) {
        String sql = "INSERT INTO votes (voter_id, candidate_id, election_id, vote_timestamp, vote_hash, ip_address, user_agent, is_verified, verification_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, vote.getVoterId());
            pstmt.setInt(2, vote.getCandidateId());
            pstmt.setInt(3, vote.getElectionId());
            pstmt.setTimestamp(4, Timestamp.valueOf(vote.getVoteTimestamp()));
            pstmt.setString(5, vote.getVoteHash());
            pstmt.setString(6, vote.getIpAddress());
            pstmt.setString(7, vote.getUserAgent());
            pstmt.setBoolean(8, vote.isVerified());
            pstmt.setString(9, vote.getVerificationStatus());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        vote.setVoteId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding vote: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get vote by ID
     */
    public Vote getVoteById(int voteId) {
        String sql = "SELECT * FROM votes WHERE vote_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voteId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToVote(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting vote by ID: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all votes
     */
    public List<Vote> getAllVotes() {
        List<Vote> votes = new ArrayList<>();
        String sql = "SELECT * FROM votes ORDER BY vote_timestamp DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                votes.add(mapResultSetToVote(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all votes: " + e.getMessage());
        }
        return votes;
    }
    
    /**
     * Get votes by election ID
     */
    public List<Vote> getVotesByElectionId(int electionId) {
        List<Vote> votes = new ArrayList<>();
        String sql = "SELECT * FROM votes WHERE election_id = ? ORDER BY vote_timestamp DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                votes.add(mapResultSetToVote(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting votes by election ID: " + e.getMessage());
        }
        return votes;
    }
    
    /**
     * Get votes by candidate ID
     */
    public List<Vote> getVotesByCandidateId(int candidateId) {
        List<Vote> votes = new ArrayList<>();
        String sql = "SELECT * FROM votes WHERE candidate_id = ? ORDER BY vote_timestamp DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, candidateId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                votes.add(mapResultSetToVote(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting votes by candidate ID: " + e.getMessage());
        }
        return votes;
    }
    
    /**
     * Get votes by voter ID
     */
    public List<Vote> getVotesByVoterId(int voterId) {
        List<Vote> votes = new ArrayList<>();
        String sql = "SELECT * FROM votes WHERE voter_id = ? ORDER BY vote_timestamp DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voterId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                votes.add(mapResultSetToVote(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting votes by voter ID: " + e.getMessage());
        }
        return votes;
    }
    
    /**
     * Get vote count by candidate in an election
     */
    public int getVoteCountByCandidateInElection(int candidateId, int electionId) {
        String sql = "SELECT COUNT(*) FROM votes WHERE candidate_id = ? AND election_id = ? AND is_verified = TRUE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, candidateId);
            pstmt.setInt(2, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting vote count by candidate in election: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Get total vote count for an election
     */
    public int getTotalVoteCountForElection(int electionId) {
        String sql = "SELECT COUNT(*) FROM votes WHERE election_id = ? AND is_verified = TRUE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total vote count for election: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Check if voter has already voted in an election
     */
    public boolean hasVoterVotedInElection(int voterId, int electionId) {
        String sql = "SELECT COUNT(*) FROM votes WHERE voter_id = ? AND election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voterId);
            pstmt.setInt(2, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking if voter has voted in election: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get vote by voter and election
     */
    public Vote getVoteByVoterAndElection(int voterId, int electionId) {
        String sql = "SELECT * FROM votes WHERE voter_id = ? AND election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voterId);
            pstmt.setInt(2, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToVote(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting vote by voter and election: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Update vote verification status
     */
    public boolean updateVoteVerification(int voteId, boolean isVerified, String verificationStatus) {
        String sql = "UPDATE votes SET is_verified = ?, verification_status = ?, verification_timestamp = CURRENT_TIMESTAMP WHERE vote_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBoolean(1, isVerified);
            pstmt.setString(2, verificationStatus);
            pstmt.setInt(3, voteId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating vote verification: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Verify vote
     */
    public boolean verifyVote(int voteId) {
        return updateVoteVerification(voteId, true, "VERIFIED");
    }
    
    /**
     * Reject vote
     */
    public boolean rejectVote(int voteId) {
        return updateVoteVerification(voteId, false, "REJECTED");
    }
    
    /**
     * Delete vote
     */
    public boolean deleteVote(int voteId) {
        String sql = "DELETE FROM votes WHERE vote_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, voteId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting vote: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get election results (candidate vote counts)
     */
    public List<Object[]> getElectionResults(int electionId) {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT c.candidate_id, c.first_name, c.last_name, c.party, COUNT(v.vote_id) as vote_count " +
            "FROM candidates c " +
            "LEFT JOIN votes v ON c.candidate_id = v.candidate_id AND v.election_id = ? AND v.is_verified = TRUE " +
            "WHERE c.is_approved = TRUE AND c.is_active = TRUE " +
            "GROUP BY c.candidate_id, c.first_name, c.last_name, c.party " +
            "ORDER BY vote_count DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] result = new Object[5];
                result[0] = rs.getInt("candidate_id");
                result[1] = rs.getString("first_name");
                result[2] = rs.getString("last_name");
                result[3] = rs.getString("party");
                result[4] = rs.getInt("vote_count");
                results.add(result);
            }
        } catch (SQLException e) {
            System.err.println("Error getting election results: " + e.getMessage());
        }
        return results;
    }
    
    /**
     * Map ResultSet to Vote object
     */
    private Vote mapResultSetToVote(ResultSet rs) throws SQLException {
        Vote vote = new Vote();
        vote.setVoteId(rs.getInt("vote_id"));
        vote.setVoterId(rs.getInt("voter_id"));
        vote.setCandidateId(rs.getInt("candidate_id"));
        vote.setElectionId(rs.getInt("election_id"));
        vote.setVoteTimestamp(rs.getTimestamp("vote_timestamp").toLocalDateTime());
        vote.setVoteHash(rs.getString("vote_hash"));
        vote.setIpAddress(rs.getString("ip_address"));
        vote.setUserAgent(rs.getString("user_agent"));
        vote.setVerified(rs.getBoolean("is_verified"));
        vote.setVerificationStatus(rs.getString("verification_status"));
        
        Timestamp verificationTimestamp = rs.getTimestamp("verification_timestamp");
        if (verificationTimestamp != null) {
            vote.setVerificationTimestamp(verificationTimestamp.toLocalDateTime());
        }
        
        return vote;
    }
}
