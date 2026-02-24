#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import xml.etree.ElementTree as ET
import shutil

# Backup original file
shutil.copy("E:/appData/health-manager-system/services/pom.xml", "E:/appData/health-manager-system/services/pom.xml.bak")

# Read and parse
with open("E:/appData/health-manager-system/services/pom.xml", "r", encoding="utf-8") as f:
    content = f.read()

# Parse
tree = ET.parse(content)

# Find and remove duplicate spring-cloud-alibaba-dependencies (keep first occurrence, remove second)
def remove_duplicate_deps(parent):
    if parent.tag == "dependency" and parent.find(".//{*}artifactId").text == "spring-cloud-alibaba-dependencies":
        parent_index = list(parent).index(parent) + 1
        # Get the comment before this dependency
        prev_sibling = parent[parent_index - 2]
        if prev_sibling is not None and prev_sibling.tag == "comment" and "spring-cloud-alibaba" in prev_sibling.text:
            print(f"Removing duplicate dependency at line {parent[parent_index].sourceline}")
            grandparent = tree.getparent(parent)
            if grandparent is not None:
                grandparent.remove(parent)
            return True
    return False

# Process all dependency elements
for elem in tree.findall(".//{*}dependency{*}"):
    if not remove_duplicate_deps(elem):
        continue

# Write back
with open("E:/appData/health-manager-system/services/pom.xml", "w", encoding="utf-8", newline="\n") as f:
    f.write(ET.tostring(tree, encoding="unicode"))

print("Fixed duplicate spring-cloud-alibaba-dependencies")
