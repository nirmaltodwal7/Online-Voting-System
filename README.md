# Online Voting System

A comprehensive Java-based online voting system that provides secure and transparent voting capabilities for elections.

## Features

### Core Functionality
- **Voter Registration**: Secure voter registration with validation
- **Authentication**: Password-based authentication with BCrypt hashing
- **Vote Casting**: Secure vote casting with integrity verification
- **Election Management**: Create and manage elections
- **Candidate Management**: Register and approve candidates
- **Results Display**: Real-time election results and statistics

### Security Features
- Password hashing using BCrypt
- Vote integrity verification with hash generation
- Duplicate vote prevention
- Voter verification system
- IP address and user agent tracking

### Data Management
- In-memory H2 database for development
- MySQL support for production
- Comprehensive data validation
- Soft delete functionality

## Project Structure

```
src/
├── main/
│   └── java/
│       └── com/
│           └── voting/
│               ├── OnlineVotingSystem.java          # Main application class
│               ├── model/                           # Entity classes
│               │   ├── Voter.java
│               │   ├── Candidate.java
│               │   ├── Election.java
│               │   └── Vote.java
│               ├── dao/                             # Data Access Objects
│               │   ├── VoterDAO.java
│               │   ├── CandidateDAO.java
│               │   ├── ElectionDAO.java
│               │   └── VoteDAO.java
│               ├── service/                         # Business logic
│               │   ├── VoterService.java
│               │   └── VotingService.java
│               └── database/                        # Database utilities
│                   ├── DatabaseConnection.java
│                   └── DatabaseInitializer.java
└── test/
    └── java/                                        # Test classes
```

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Git

## Installation and Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd online-voting-system
```

### 2. Build the Project
```bash
mvn clean compile
```

### 3. Run the Application
```bash
mvn exec:java -Dexec.mainClass="com.voting.OnlineVotingSystem"
```

Or compile and run directly:
```bash
mvn clean package
java -cp target/classes com.voting.OnlineVotingSystem
```

## Usage

### 1. Main Menu Options
- **Register as Voter**: Create a new voter account
- **Login as Voter**: Authenticate with email and password
- **View Active Elections**: See currently active elections
- **View Election Results**: View results of completed elections
- **Exit**: Close the application

### 2. Voter Registration
When registering as a voter, you'll need to provide:
- Personal information (name, email, phone, date of birth, gender)
- Address information (address, city, state, zip code)
- Government-issued voter ID number
- Secure password (minimum 8 characters with uppercase, lowercase, and digit)

### 3. Voting Process
1. Login with your registered credentials
2. Select an active election
3. Choose from available candidates
4. Confirm your vote
5. Vote is cast and verified automatically

### 4. Sample Data
The system comes with sample data for testing:
- **Admin Account**: username: `admin`, password: `password`
- **Sample Voters**: 3 pre-registered voters with verified status
- **Sample Candidates**: 3 candidates for Mayor position
- **Sample Election**: 2024 Mayoral Election

## Database Schema

### Tables
- **voters**: Voter registration and authentication data
- **candidates**: Candidate information and approval status
- **elections**: Election details and status
- **votes**: Vote records with integrity verification
- **admins**: Administrator accounts

### Key Relationships
- One voter can cast one vote per election
- Multiple candidates can run for the same position
- Votes are linked to voters, candidates, and elections

## Security Considerations

### Implemented Security Measures
1. **Password Security**: BCrypt hashing with salt
2. **Vote Integrity**: Hash-based verification
3. **Duplicate Prevention**: Database constraints
4. **Input Validation**: Comprehensive data validation
5. **Authentication**: Secure login system

### Production Recommendations
1. Use HTTPS for all communications
2. Implement session management
3. Add audit logging
4. Use production database (MySQL/PostgreSQL)
5. Implement rate limiting
6. Add CAPTCHA for registration
7. Implement two-factor authentication
8. Regular security audits

## Configuration

### Database Configuration
The system uses H2 in-memory database by default. To use MySQL:

1. Update `pom.xml` to include MySQL driver
2. Modify `DatabaseConnection.java` with MySQL connection details
3. Update connection string, username, and password

### Application Properties
Key configuration options in `DatabaseConnection.java`:
- Database URL
- Username and password
- Connection pool settings

## Testing

### Running Tests
```bash
mvn test
```

### Manual Testing
1. Register multiple voters
2. Create test elections
3. Cast votes and verify results
4. Test edge cases (duplicate votes, invalid data)

## API Documentation

### Service Classes

#### VoterService
- `registerVoter(Voter voter, String password)`: Register new voter
- `authenticateVoter(String email, String password)`: Authenticate voter
- `updateVoter(Voter voter)`: Update voter information
- `changePassword(int voterId, String oldPassword, String newPassword)`: Change password

#### VotingService
- `castVote(int voterId, int candidateId, int electionId, String ipAddress, String userAgent)`: Cast vote
- `getElectionResults(int electionId)`: Get election results
- `getActiveElections()`: Get active elections
- `canVoteInElection(int voterId, int electionId)`: Check voting eligibility

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Ensure H2 driver is in classpath
   - Check database URL format

2. **Authentication Failed**
   - Verify email and password
   - Check if account is verified

3. **Vote Casting Failed**
   - Ensure election is active
   - Check if voter has already voted
   - Verify candidate is approved

4. **Build Errors**
   - Ensure Java 11+ is installed
   - Check Maven version
   - Run `mvn clean` before building

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in the repository
- Check the troubleshooting section
- Review the code documentation

## Future Enhancements

- Web-based interface
- Real-time notifications
- Advanced reporting
- Mobile application
- Blockchain integration
- Multi-language support
- Advanced analytics
- Email notifications
- SMS verification
