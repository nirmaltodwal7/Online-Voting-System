@echo off
echo Building Online Voting System...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo Starting Online Voting System...
call mvn exec:java -Dexec.mainClass="com.voting.OnlineVotingSystem"

pause
