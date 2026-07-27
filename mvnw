#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup batch script, version 3.3.2
#
# Optional ENV vars
#   MVNW_REPOURL - repo url base for downloading maven distribution
#   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
#   MVNW_VERBOSE - true: enable verbose log; others: silence the output
# ----------------------------------------------------------------------------

# OS specific support
cygwin=false;
mingw=false
case "$(uname)" in
  CYGWIN*) cygwin=true ;;
  MINGW*) mingw=true;;
esac

# Resolve links - $0 may be a link
PRG="$0"
while [ -h "$PRG" ] ; do
  ls=$(ls -ld "$PRG")
  link=$(expr "$ls" : '.*-> \(.*\)$')
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG="$(dirname "$PRG")/$link"
  fi
done
PRGDIR=$(dirname "$PRG")
MAVEN_PROJECTBASEDIR=${MAVEN_BASEDIR:-"$PRGDIR"}

# Find Java
if [ -n "$JAVA_HOME" ] ; then
  if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
    JAVACMD="$JAVA_HOME/jre/sh/java"
  else
    JAVACMD="$JAVA_HOME/bin/java"
  fi
  if [ ! -x "$JAVACMD" ] ; then
    echo "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME" >&2
    echo "Please set the JAVA_HOME variable in your environment to match the" >&2
    echo "location of your Java installation." >&2
    exit 1
  fi
else
  JAVACMD=$(command -v java)
  if [ ! -x "$JAVACMD" ] ; then
    echo "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH." >&2
    echo "Please set the JAVA_HOME variable in your environment to match the" >&2
    echo "location of your Java installation." >&2
    exit 1
  fi
fi

# Read wrapper properties
WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"
if [ ! -f "$WRAPPER_PROPERTIES" ]; then
  echo "ERROR: Could not find .mvn/wrapper/maven-wrapper.properties" >&2
  exit 1
fi

DIST_URL=$(grep 'distributionUrl=' "$WRAPPER_PROPERTIES" | cut -d'=' -f2-)
WRAPPER_DIR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper"
MAVEN_DIST_NAME=$(basename "$DIST_URL" .zip)
MAVEN_HOME_DIR="$WRAPPER_DIR/$MAVEN_DIST_NAME"

# Download Maven if not available
if [ ! -f "$MAVEN_HOME_DIR/bin/mvn" ]; then
  echo "Downloading Maven from $DIST_URL..."
  MAVEN_ZIP="$WRAPPER_DIR/maven-dist.zip"

  if command -v curl > /dev/null; then
    curl -fsSL -o "$MAVEN_ZIP" "$DIST_URL"
  elif command -v wget > /dev/null; then
    wget -q -O "$MAVEN_ZIP" "$DIST_URL"
  else
    echo "ERROR: Cannot download Maven. Install curl or wget." >&2
    exit 1
  fi

  echo "Extracting Maven..."
  unzip -qo "$MAVEN_ZIP" -d "$WRAPPER_DIR"
  rm -f "$MAVEN_ZIP"

  if [ ! -f "$MAVEN_HOME_DIR/bin/mvn" ]; then
    echo "ERROR: Failed to extract Maven distribution." >&2
    exit 1
  fi
  chmod +x "$MAVEN_HOME_DIR/bin/mvn"
fi

# Run Maven
exec "$MAVEN_HOME_DIR/bin/mvn" "$@"
