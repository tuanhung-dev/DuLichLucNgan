#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
wrapper_dir="$project_dir/.mvn/wrapper"
wrapper_jar="$wrapper_dir/maven-wrapper.jar"
java_cmd=java
if [ -n "${JAVA_HOME:-}" ]; then
    java_cmd="$JAVA_HOME/bin/java"
fi

if [ ! -f "$wrapper_jar" ]; then
    "$java_cmd" "$wrapper_dir/DownloadMavenWrapper.java" "$wrapper_dir"
fi

cd "$project_dir"
exec "$java_cmd" "-Dmaven.multiModuleProjectDirectory=$project_dir" -cp "$wrapper_jar" \
    org.apache.maven.wrapper.MavenWrapperMain "$@"
