# Use an OpenJDK base image
FROM openjdk:11-jdk-slim

# Set the working directory inside the container
WORKDIR /usr/src/app

# Copy all source code files to the container
COPY src/ ./src/

# Compile the Java files
RUN javac src/**/*.java

# Expose the port your server will listen on
EXPOSE 1111 1112 1113 1114 1115

# Define an entry point for the server
ENTRYPOINT ["java", "-cp", "src", "server.ServerApp"]

# Default command to start the server on port 1111
CMD ["1111"]