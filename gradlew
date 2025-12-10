#!/usr/bin/env sh

# Check if we are running in Cygwin or MSYS2
if [ -n "$MSYSTEM" ] ; then
  cygwin=false
  case "$MSYSTEM" in
    MINGW*|MSYS*)
      ;;
    CYGWIN*)
      cygwin=true
      ;;
  esac
else
  cygwin=false
  case "$(uname)" in
    CYGWIN*) cygwin=true ;;
  esac
fi

# Determine the directory of this script
PRG="$0"
while [ -h "$PRG" ] ; do
  ls="$(ls -ld "$PRG")"
  link="${ls#*-> }"
  if expr "$link" : '/.*' >/dev/null; then
    PRG="$link"
  else
    PRG="$(dirname "$PRG")/$link"
  fi
done
SAVED="$(pwd)"
cd "$(dirname "$PRG")" >/dev/null
APP_HOME="$(pwd -P)"
cd "$SAVED" >/dev/null

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        echo "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME" >&2
        exit 1
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || { echo "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH." >&2; exit 1; }
fi

if $cygwin ; then
    APP_HOME="$(cygpath --path --mixed "$APP_HOME")"
    CLASSPATH="$(cygpath --path --mixed "$CLASSPATH")"
    JAVACMD="$(cygpath --unix "$JAVACMD")"
fi

# Increase the maximum file descriptors if we can.
if [ "$cygwin" = false ] ; then
  if [ "$OSTYPE" = darwin* ] ; then
    ulimit -n 2048
  else
    ulimit -n 1024
  fi
fi

exec "$JAVACMD" -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
