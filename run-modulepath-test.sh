#!/bin/sh
# Runs the prototype on the module path. It packages the prototype's classes as an automatic module, compiles the
# application module in src/test/modulepath, and runs its checks with java --module-path on a JVM whose default
# locale is German. Exits non-zero if a check fails. Set MVN to the Maven command if mvn is not on the PATH, and
# I18N_CORE to test another i18n-core version than the one in pom.xml.
set -e
cd "$(dirname "$0")"
MVN="${MVN:-mvn}"
OUT=target/modulepath-test
VERSION_ARG=""
if [ -n "$I18N_CORE" ]; then VERSION_ARG="-Di18n-core.version=$I18N_CORE"; fi
rm -rf "$OUT"
mkdir -p "$OUT/mods" "$OUT/app"
"$MVN" -q compile $VERSION_ARG
"$MVN" -q dependency:build-classpath -Dmdep.outputFile="$OUT/classpath.txt" -DincludeScope=compile $VERSION_ARG
# Compile and provided dependencies; the provided Servlet API stands in for the servlet container.
tr ':' '\n' < "$OUT/classpath.txt" \
    | while read -r jar || [ -n "$jar" ]; do cp "$jar" "$OUT/mods/"; done
printf 'Automatic-Module-Name: dev.javai18n.vaadin\n' > "$OUT/manifest.txt"
jar --create --file "$OUT/mods/i18n-vaadin-prototype.jar" --manifest "$OUT/manifest.txt" -C target/classes dev
SRC=src/test/modulepath/com.example.vaadin
javac --module-path "$OUT/mods" -d "$OUT/app" $(find "$SRC" -name '*.java')
(cd "$SRC" && find . -type f ! -name '*.java' -exec sh -c 'mkdir -p "$0/$(dirname "$1")" && cp "$1" "$0/$1"' "$OLDPWD/$OUT/app" {} \;)
java --module-path "$OUT/mods:$OUT/app" --add-modules ALL-MODULE-PATH -Duser.language=de -Duser.country=DE \
    -m com.example.vaadin/com.example.ModulePathTest
