#!/usr/bin/env sh
chmod +x gradlew
./gradlew build -x test
java -jar build/libs/LUMI-0.0.1-SNAPSHOT.jar
