package com.voting.model;

import java.time.LocalDateTime;

/**
 * Vote entity class representing a vote cast in the voting system
 */
public class Vote {
    private int voteId;
    private int voterId;
    private int candidateId;
    private int electionId;
    private LocalDateTime voteTimestamp;
    private String voteHash; // Hash for vote integrity verification
    private String ipAddress; // IP address of the voter
    private String userAgent; // Browser/device information
    private boolean isVerified; // Whether the vote has been verified
    private String verificationStatus; // VERIFIED, PENDING, FAILED
    private LocalDateTime verificationTimestamp;

    // Default constructor
    public Vote() {
        this.voteTimestamp = LocalDateTime.now();
        this.isVerified = false;
        this.verificationStatus = "PENDING";
    }

    // Constructor with basic information
    public Vote(int voterId, int candidateId, int electionId, String ipAddress, String userAgent) {
        this();
        this.voterId = voterId;
        this.candidateId = candidateId;
        this.electionId = electionId;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }

    // Getters and Setters
    public int getVoteId() {
        return voteId;
    }

    public void setVoteId(int voteId) {
        this.voteId = voteId;
    }

    public int getVoterId() {
        return voterId;
    }

    public void setVoterId(int voterId) {
        this.voterId = voterId;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public int getElectionId() {
        return electionId;
    }

    public void setElectionId(int electionId) {
        this.electionId = electionId;
    }

    public LocalDateTime getVoteTimestamp() {
        return voteTimestamp;
    }

    public void setVoteTimestamp(LocalDateTime voteTimestamp) {
        this.voteTimestamp = voteTimestamp;
    }

    public String getVoteHash() {
        return voteHash;
    }

    public void setVoteHash(String voteHash) {
        this.voteHash = voteHash;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public LocalDateTime getVerificationTimestamp() {
        return verificationTimestamp;
    }

    public void setVerificationTimestamp(LocalDateTime verificationTimestamp) {
        this.verificationTimestamp = verificationTimestamp;
    }

    /**
     * Generate a hash for vote integrity verification
     * @return hash string
     */
    public String generateVoteHash() {
        String data = voterId + ":" + candidateId + ":" + electionId + ":" + voteTimestamp.toString();
        return String.valueOf(data.hashCode());
    }

    /**
     * Verify the vote hash
     * @return true if hash is valid
     */
    public boolean verifyVoteHash() {
        if (voteHash == null) return false;
        String expectedHash = generateVoteHash();
        return voteHash.equals(expectedHash);
    }

    @Override
    public String toString() {
        return "Vote{" +
                "voteId=" + voteId +
                ", voterId=" + voterId +
                ", candidateId=" + candidateId +
                ", electionId=" + electionId +
                ", voteTimestamp=" + voteTimestamp +
                ", verificationStatus='" + verificationStatus + '\'' +
                ", isVerified=" + isVerified +
                '}';
    }
}
