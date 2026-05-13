#!/bin/bash
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
find src/main/java -name '*.java' > /tmp/property_files.txt
javac -d out @/tmp/property_files.txt
java -cp out com.propertymanagement.components.MainFrame
