#!/bin/bash
# Fix duplicate spring-cloud-alibaba-dependencies in pom.xml

INPUT="E:/appData/health-manager-system/services/pom.xml"
OUTPUT="E:/appData/health-manager-system/services/pom-fixed.xml"

# Remove the second occurrence (lines ~95-104)
awk '
BEGIN { found = 0 }
/<!-- Spring Cloud Dependencies -->/ { found = 0; next }
/<dependency>/ {
    if (found == 1) {
        # Skip first occurrence
        found++
    } else {
        print $0 > OUTPUT
        exit
    }
}
' "$INPUT"

# Add back the rest of the file after line 87
awk 'NR >= 87 && NR <= 93' "$INPUT" >> "$OUTPUT"

echo "Fixed duplicate spring-cloud-alibaba-dependencies"
