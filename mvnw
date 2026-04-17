#!/bin/sh
# Maven Wrapper script for Unix
MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$(cd "$(dirname "$0")" && pwd)}"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

if [ -f "$MAVEN_WRAPPER_JAR" ]; then
  exec java $MAVEN_OPTS -jar "$MAVEN_WRAPPER_JAR" "$@"
else
  echo "Maven wrapper JAR not found. Falling back to mvn command."
  exec mvn "$@"
fi
