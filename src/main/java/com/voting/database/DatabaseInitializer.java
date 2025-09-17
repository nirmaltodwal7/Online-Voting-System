package com.voting.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database initialization class for creating tables and initial data
 */
public class DatabaseInitializer {
    
    /**
     * Initialize database with all required tables
     */
    public static void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create voters table
            String createVotersTable = "CREATE TABLE IF NOT EXISTS voters (" +
                "voter_id INT AUTO_INCREMENT PRIMARY KEY," +
                "first_name VARCHAR(50) NOT NULL," +
                "last_name VARCHAR(50) NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "phone_number VARCHAR(15)," +
                "date_of_birth DATE NOT NULL," +
                "gender VARCHAR(10)," +
                "address VARCHAR(200)," +
                "city VARCHAR(50)," +
                "state VARCHAR(50)," +
                "zip_code VARCHAR(10)," +
                "voter_id_number VARCHAR(20) UNIQUE NOT NULL," +
                "password_hash VARCHAR(255) NOT NULL," +
                "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "is_verified BOOLEAN DEFAULT FALSE," +
                "is_active BOOLEAN DEFAULT TRUE," +
                "verification_status VARCHAR(20) DEFAULT 'PENDING'" +
                ")";
            
            // Create candidates table
            String createCandidatesTable = "CREATE TABLE IF NOT EXISTS candidates (" +
                "candidate_id INT AUTO_INCREMENT PRIMARY KEY," +
                "first_name VARCHAR(50) NOT NULL," +
                "last_name VARCHAR(50) NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "phone_number VARCHAR(15)," +
                "date_of_birth DATE NOT NULL," +
                "gender VARCHAR(10)," +
                "address VARCHAR(200)," +
                "city VARCHAR(50)," +
                "state VARCHAR(50)," +
                "zip_code VARCHAR(10)," +
                "party VARCHAR(50)," +
                "position VARCHAR(100) NOT NULL," +
                "biography TEXT," +
                "qualifications TEXT," +
                "manifesto TEXT," +
                "profile_image_url VARCHAR(255)," +
                "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "is_approved BOOLEAN DEFAULT FALSE," +
                "is_active BOOLEAN DEFAULT TRUE," +
                "approval_status VARCHAR(20) DEFAULT 'PENDING'" +
                ")";
            
            // Create elections table
            String createElectionsTable = "CREATE TABLE IF NOT EXISTS elections (" +
                "election_id INT AUTO_INCREMENT PRIMARY KEY," +
                "election_name VARCHAR(100) NOT NULL," +
                "description TEXT," +
                "position VARCHAR(100) NOT NULL," +
                "start_date TIMESTAMP NOT NULL," +
                "end_date TIMESTAMP NOT NULL," +
                "registration_start_date TIMESTAMP," +
                "registration_end_date TIMESTAMP," +
                "status VARCHAR(20) DEFAULT 'UPCOMING'," +
                "location VARCHAR(100)," +
                "total_voters INT DEFAULT 0," +
                "total_votes INT DEFAULT 0," +
                "is_public BOOLEAN DEFAULT TRUE," +
                "created_by VARCHAR(100)," +
                "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            
            // Create votes table
            String createVotesTable = "CREATE TABLE IF NOT EXISTS votes (" +
                "vote_id INT AUTO_INCREMENT PRIMARY KEY," +
                "voter_id INT NOT NULL," +
                "candidate_id INT NOT NULL," +
                "election_id INT NOT NULL," +
                "vote_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "vote_hash VARCHAR(255)," +
                "ip_address VARCHAR(45)," +
                "user_agent VARCHAR(500)," +
                "is_verified BOOLEAN DEFAULT FALSE," +
                "verification_status VARCHAR(20) DEFAULT 'PENDING'," +
                "verification_timestamp TIMESTAMP," +
                "FOREIGN KEY (voter_id) REFERENCES voters(voter_id)," +
                "FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id)," +
                "FOREIGN KEY (election_id) REFERENCES elections(election_id)," +
                "UNIQUE KEY unique_vote_per_election (voter_id, election_id)" +
                ")";
            
            // Create admin table
            String createAdminTable = "CREATE TABLE IF NOT EXISTS admins (" +
                "admin_id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "password_hash VARCHAR(255) NOT NULL," +
                "first_name VARCHAR(50) NOT NULL," +
                "last_name VARCHAR(50) NOT NULL," +
                "role VARCHAR(20) DEFAULT 'ADMIN'," +
                "is_active BOOLEAN DEFAULT TRUE," +
                "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            
            // Execute table creation statements
            stmt.execute(createVotersTable);
            stmt.execute(createCandidatesTable);
            stmt.execute(createElectionsTable);
            stmt.execute(createVotesTable);
            stmt.execute(createAdminTable);
            
            System.out.println("Database tables created successfully.");
            
            // Insert sample data
            insertSampleData(stmt);
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Insert sample data for testing
     */
    private static void insertSampleData(Statement stmt) throws SQLException {
        // Insert sample admin
        String insertAdmin = "INSERT INTO admins (username, email, password_hash, first_name, last_name, role) " +
            "VALUES ('admin', 'admin@voting.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'System', 'Administrator', 'SUPER_ADMIN') " +
            "ON DUPLICATE KEY UPDATE username = username";
        
        // Insert sample voters
        String insertVoters = "INSERT INTO voters (first_name, last_name, email, phone_number, date_of_birth, gender, address, city, state, zip_code, voter_id_number, password_hash, is_verified, verification_status) " +
            "VALUES " +
            "('John', 'Doe', 'john.doe@email.com', '1234567890', '1990-01-15', 'Male', '123 Main St', 'New York', 'NY', '10001', 'VOTER001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', TRUE, 'VERIFIED'), " +
            "('Jane', 'Smith', 'jane.smith@email.com', '1234567891', '1985-05-20', 'Female', '456 Oak Ave', 'Los Angeles', 'CA', '90210', 'VOTER002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', TRUE, 'VERIFIED'), " +
            "('Bob', 'Johnson', 'bob.johnson@email.com', '1234567892', '1992-12-10', 'Male', '789 Pine Rd', 'Chicago', 'IL', '60601', 'VOTER003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', TRUE, 'VERIFIED') " +
            "ON DUPLICATE KEY UPDATE email = email";
        
        // Insert sample candidates
        String insertCandidates = "INSERT INTO candidates (first_name, last_name, email, phone_number, date_of_birth, gender, address, city, state, zip_code, party, position, biography, qualifications, is_approved, approval_status) " +
            "VALUES " +
            "('Alice', 'Williams', 'alice.williams@email.com', '1234567893', '1980-03-25', 'Female', '321 Elm St', 'New York', 'NY', '10002', 'Democratic Party', 'Mayor', 'Experienced public servant with 10 years in city government.', 'MBA in Public Administration, Former City Council Member', TRUE, 'APPROVED'), " +
            "('Charlie', 'Brown', 'charlie.brown@email.com', '1234567894', '1975-08-12', 'Male', '654 Maple Ave', 'New York', 'NY', '10003', 'Republican Party', 'Mayor', 'Business leader focused on economic development and job creation.', 'MBA in Business, CEO of Tech Company', TRUE, 'APPROVED'), " +
            "('Diana', 'Davis', 'diana.davis@email.com', '1234567895', '1988-11-30', 'Female', '987 Cedar Ln', 'New York', 'NY', '10004', 'Independent', 'Mayor', 'Community activist and environmental advocate.', 'PhD in Environmental Science, Non-profit Director', TRUE, 'APPROVED') " +
            "ON DUPLICATE KEY UPDATE email = email";
        
        // Insert sample election
        String insertElection = "INSERT INTO elections (election_name, description, position, start_date, end_date, registration_start_date, registration_end_date, status, location, total_voters, is_public, created_by) " +
            "VALUES ('2024 Mayoral Election', 'Election for the Mayor of New York City', 'Mayor', " +
            "DATEADD('DAY', 1, CURRENT_TIMESTAMP), " +
            "DATEADD('DAY', 2, CURRENT_TIMESTAMP), " +
            "DATEADD('DAY', -30, CURRENT_TIMESTAMP), " +
            "DATEADD('DAY', -1, CURRENT_TIMESTAMP), " +
            "'UPCOMING', 'New York City', 3, TRUE, 'admin') " +
            "ON DUPLICATE KEY UPDATE election_name = election_name";
        
        try {
            stmt.execute(insertAdmin);
            stmt.execute(insertVoters);
            stmt.execute(insertCandidates);
            stmt.execute(insertElection);
            System.out.println("Sample data inserted successfully.");
        } catch (SQLException e) {
            System.out.println("Sample data may already exist or there was an error: " + e.getMessage());
        }
    }
}
