#!/bin/bash
# Compile script for RMI Bank System
# Compiles all Java files to the dist directory

echo "Compiling RMI Bank System..."
javac -d build rmi/*.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful!"
    echo "✓ Compiled classes are in the build/ directory"
    echo ""
    echo "To run the server: java -cp build rmi.BankRMIServer"
    echo "To run the client: java -cp build rmi.BankRMIClient"
else
    echo "✗ Compilation failed!"
    exit 1
fi
