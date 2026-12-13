# CS-230 - Group 3 - Chip's Challenge

## Required Dependencies
This project requires the following to build:
- Java Development Kit 21
- Maven

## Building
To compile and run the project run the following command in the project root:
```
mvn clean compile javafx:run
```

To build the project and produce an executable jar file and a JRE image that can run it
the following command can be used:
```
mvn clean compile package javafx:jlink
```

To build the documentation run:
```
mvn javadoc:javadoc
```

## Running
The program can then be run with the following command:
```
target/image/bin/java -jar target/chip-1.0.0.jar
```

