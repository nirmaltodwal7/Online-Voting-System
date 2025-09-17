#!/bin/bash

echo "Building Online Voting System..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo "Starting Online Voting System..."
mvn exec:java -Dexec.mainClass="com.voting.OnlineVotingSystem"
