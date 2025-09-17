package com.voting.service;

import com.voting.dao.*;
import com.voting.model.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for Voting business logic
 */
public class VotingService {
    private VoterDAO voterDAO;
    private CandidateDAO candidateDAO;
    private ElectionDAO electionDAO;
    private VoteDAO voteDAO;
    
    public VotingService() {
        this.voterDAO = new VoterDAO();
        this.candidateDAO = new CandidateDAO();
        this.electionDAO = new ElectionDAO();
        this.voteDAO = new VoteDAO();
    }
    
    /**
     * Cast a vote
     */
    public boolean castVote(int voterId, int candidateId, int electionId, String ipAddress, String userAgent) {
        // Validate voter
        Voter voter = voterDAO.getVoterById(voterId);
        if (voter == null || !voter.isActive() || !voter.isVerified()) {
            System.err.println("Invalid or unverified voter");
            return false;
        }
        
        // Validate candidate
        Candidate candidate = candidateDAO.getCandidateById(candidateId);
        if (candidate == null || !candidate.isActive() || !candidate.isApproved()) {
            System.err.println("Invalid or unapproved candidate");
            return false;
        }
        
        // Validate election
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.err.println("Invalid election");
            return false;
        }
        
        // Check if election is active
        if (!"ACTIVE".equals(election.getStatus())) {
            System.err.println("Election is not active");
            return false;
        }
        
        // Check if voting period is open
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartDate()) || now.isAfter(election.getEndDate())) {
            System.err.println("Voting period is not open");
            return false;
        }
        
        // Check if voter has already voted in this election
        if (voteDAO.hasVoterVotedInElection(voterId, electionId)) {
            System.err.println("Voter has already voted in this election");
            return false;
        }
        
        // Check if candidate is running in this election
        if (!candidate.getPosition().equals(election.getPosition())) {
            System.err.println("Candidate is not running for this position");
            return false;
        }
        
        // Create vote
        Vote vote = new Vote(voterId, candidateId, electionId, ipAddress, userAgent);
        vote.setVoteHash(vote.generateVoteHash());
        
        // Add vote to database
        boolean success = voteDAO.addVote(vote);
        
        if (success) {
            // Update election vote count
            int totalVotes = voteDAO.getTotalVoteCountForElection(electionId);
            electionDAO.updateElectionVoteCount(electionId, totalVotes);
            
            // Verify the vote
            voteDAO.verifyVote(vote.getVoteId());
        }
        
        return success;
    }
    
    /**
     * Get election results
     */
    public List<Object[]> getElectionResults(int electionId) {
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.err.println("Invalid election");
            return null;
        }
        
        return voteDAO.getElectionResults(electionId);
    }
    
    /**
     * Get active elections
     */
    public List<Election> getActiveElections() {
        return electionDAO.getActiveElections();
    }
    
    /**
     * Get upcoming elections
     */
    public List<Election> getUpcomingElections() {
        return electionDAO.getUpcomingElections();
    }
    
    /**
     * Get completed elections
     */
    public List<Election> getCompletedElections() {
        return electionDAO.getCompletedElections();
    }
    
    /**
     * Get candidates for an election
     */
    public List<Candidate> getCandidatesForElection(int electionId) {
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.err.println("Invalid election");
            return null;
        }
        
        return candidateDAO.getCandidatesByPosition(election.getPosition());
    }
    
    /**
     * Check if voter can vote in election
     */
    public boolean canVoteInElection(int voterId, int electionId) {
        Voter voter = voterDAO.getVoterById(voterId);
        if (voter == null || !voter.isActive() || !voter.isVerified()) {
            return false;
        }
        
        Election election = electionDAO.getElectionById(electionId);
        if (election == null || !"ACTIVE".equals(election.getStatus())) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartDate()) || now.isAfter(election.getEndDate())) {
            return false;
        }
        
        return !voteDAO.hasVoterVotedInElection(voterId, electionId);
    }
    
    /**
     * Get voter's vote history
     */
    public List<Vote> getVoterVoteHistory(int voterId) {
        return voteDAO.getVotesByVoterId(voterId);
    }
    
    /**
     * Get vote count for a candidate in an election
     */
    public int getVoteCountForCandidate(int candidateId, int electionId) {
        return voteDAO.getVoteCountByCandidateInElection(candidateId, electionId);
    }
    
    /**
     * Get total vote count for an election
     */
    public int getTotalVoteCountForElection(int electionId) {
        return voteDAO.getTotalVoteCountForElection(electionId);
    }
    
    /**
     * Start an election
     */
    public boolean startElection(int electionId) {
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.err.println("Invalid election");
            return false;
        }
        
        if (!"UPCOMING".equals(election.getStatus())) {
            System.err.println("Election is not in UPCOMING status");
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartDate())) {
            System.err.println("Election start time has not arrived");
            return false;
        }
        
        return electionDAO.updateElectionStatus(electionId, "ACTIVE");
    }
    
    /**
     * End an election
     */
    public boolean endElection(int electionId) {
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.err.println("Invalid election");
            return false;
        }
        
        if (!"ACTIVE".equals(election.getStatus())) {
            System.err.println("Election is not active");
            return false;
        }
        
        return electionDAO.updateElectionStatus(electionId, "COMPLETED");
    }
    
    /**
     * Get election statistics
     */
    public ElectionStatistics getElectionStatistics(int electionId) {
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            return null;
        }
        
        int totalVotes = voteDAO.getTotalVoteCountForElection(electionId);
        int totalVoters = election.getTotalVoters();
        double voterTurnout = totalVoters > 0 ? (double) totalVotes / totalVoters * 100 : 0.0;
        
        return new ElectionStatistics(electionId, election.getElectionName(), 
                                    totalVoters, totalVotes, voterTurnout);
    }
    
    /**
     * Inner class for election statistics
     */
    public static class ElectionStatistics {
        private int electionId;
        private String electionName;
        private int totalVoters;
        private int totalVotes;
        private double voterTurnout;
        
        public ElectionStatistics(int electionId, String electionName, 
                                int totalVoters, int totalVotes, double voterTurnout) {
            this.electionId = electionId;
            this.electionName = electionName;
            this.totalVoters = totalVoters;
            this.totalVotes = totalVotes;
            this.voterTurnout = voterTurnout;
        }
        
        // Getters
        public int getElectionId() { return electionId; }
        public String getElectionName() { return electionName; }
        public int getTotalVoters() { return totalVoters; }
        public int getTotalVotes() { return totalVotes; }
        public double getVoterTurnout() { return voterTurnout; }
        
        @Override
        public String toString() {
            return String.format("Election Statistics for %s:\n" +
                               "Total Voters: %d\n" +
                               "Total Votes: %d\n" +
                               "Voter Turnout: %.2f%%",
                               electionName, totalVoters, totalVotes, voterTurnout);
        }
    }
}
