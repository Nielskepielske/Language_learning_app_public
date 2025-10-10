jpackage   --name LanguageLearningApp   --input target/   --main-jar final_app-1.0-SNAPSHOT.jar   --main-class com.final_app.Starter   --type deb   --icon src/main/resources/com/final_app/icons/appIcon_t.png   --java-options "--enable-preview"

## Version 2
$JAVA_HOME/bin/jpackage   \
  --name LanguageLearningApp   --input target/   \
  --main-jar final_app-1.0-SNAPSHOT.jar   --main-class com.final_app.Starter   \
  --type deb   \
  --icon src/main/resources/com/final_app/icons/appIcon_t.png   \
  --runtime-image target/final-app-runtime \
  --java-options "--enable-preview"

## Version 3

jlink \
  --module-path $JAVA_HOME/jmods:/opt/javafx-sdk-24/javafx-jmods-24.0.2 \
  --add-modules java.base,java.logging,javafx.controls,javafx.fxml,javafx.media,javafx.graphics \
  --output target/final-app-runtime \
  --compress 2 \
  --no-header-files \
  --no-man-pages

$JAVA_HOME/bin/jpackage   \
  --name LanguageLearningApp   --input target/   \
  --main-jar final_app-1.0-SNAPSHOT.jar   \
  --main-class com.final_app.Main   \
  --type deb   \
  --icon src/main/resources/com/final_app/icons/appIcon_t.png   \
  --runtime-image target/final-app-runtime \
  --module-path $JAVA_HOME/jmods:/opt/javafx-sdk-24/javafx-jmods-24.0.2 \
  --add-modules java.base,java.logging,java.sql,java.naming,javafx.controls,javafx.fxml,javafx.media \
  --java-options "--enable-preview --enable-native-access=javafx.graphics"

## version 4
jlink \
  --module-path $JAVA_HOME/jmods:/opt/javafx-sdk-24/javafx-jmods-24.0.2 \
  --add-modules java.base,java.logging,java.sql,java.naming,javafx.controls,javafx.fxml,javafx.media \
  --output target/final-app-runtime


$JAVA_HOME/bin/jpackage   \
  --name LanguageLearningApp   --input target/   \
  --main-jar final_app-1.0-SNAPSHOT.jar   \
  --main-class com.final_app.Main   \
  --type deb   \
  --icon src/main/resources/com/final_app/icons/appIcon_t.png   \
  --runtime-image target/final-app-runtime \
  --java-options "--enable-preview --enable-native-access=javafx.graphics"

## version 5
jlink \
  --module-path $JAVA_HOME/jmods:/opt/javafx-sdk-24/javafx-jmods-24.0.2 \
  --add-modules java.base,java.logging,java.sql,java.naming,javafx.controls,javafx.fxml,javafx.media,jdk.zipfs \
  --output target/final-app-runtime


$JAVA_HOME/bin/jpackage   \
  --name LanguageLearningApp   --input target/   \
  --main-jar final_app-1.0-SNAPSHOT.jar   \
  --main-class com.final_app.Main   \
  --type deb   \
  --icon src/main/resources/com/final_app/icons/appIcon_t.png   \
  --runtime-image target/final-app-runtime \
  --java-options "--enable-preview --enable-native-access=javafx.graphics"

## Version 5 : Automatic installation file
This automatically looks at where your java is located. This means you do need the neccesary installations of java and jmods when running.

```bash
```
#!/bin/bash
set -e

APP_NAME="LanguageLearningApp"
MAIN_CLASS="com.final_app.Main"
MAIN_JAR="final_app-1.0-SNAPSHOT.jar"
ICON_PATH="src/main/resources/com/final_app/icons/appIcon_t.png"
JAVA_MODULES="java.base,java.logging,java.sql,java.naming,javafx.controls,javafx.fxml,javafx.media,jdk.zipfs"

# --- Detect OS ---
OS=$(uname -s)
if [[ "$OS" == "Linux" ]]; then
  PKG_TYPE="deb"
elif [[ "$OS" == "Darwin" ]]; then
  PKG_TYPE="pkg"
elif [[ "$OS" =~ MINGW|MSYS|CYGWIN ]]; then
  PKG_TYPE="msi"
else
  echo "Unsupported OS: $OS"
  exit 1
fi
# --- Detect JAVA_HOME ---
if [ -z "$JAVA_HOME" ]; then
  JAVA_PATH=$(readlink -f "$(which java)")
  # Go two levels up to find JAVA_HOME
  JAVA_HOME=$(dirname $(dirname "$JAVA_PATH"))
  echo "Detected JAVA_HOME = $JAVA_HOME"
else
  echo "Using JAVA_HOME = $JAVA_HOME"
fi

# --- Detect JMODS ---
if [ -d "$JAVA_HOME/jmods" ]; then
  JMODS_PATH="$JAVA_HOME/jmods"
  echo "Found JMODS = $JMODS_PATH"
else
  echo "ERROR: Could not find jmods in $JAVA_HOME"
  exit 1
fi

# --- Detect JDK version ---
JAVA_VERSION=$("$JAVA_HOME/bin/java" -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
JAVA_MAJOR=$(echo $JAVA_VERSION | awk -F. '{print $1}')
echo "Detected Java version: $JAVA_VERSION (major=$JAVA_MAJOR)"

# --- Detect JavaFX jmods ---
# Look for matching version of JavaFX
JAVAFX_JMODS=""

# Example: You should have directories like javafx-jmods-21.0.2, javafx-jmods-24.0.2 etc.
for dir in "$PWD"/javafx-jmods-* "/opt/javafx-sdk-"*"/javafx-jmods-"* "/opt/javafx-jmods-"*; do
  if [ -d "$dir" ]; then
    # Extract major version from folder name
    DIR_VER=$(basename "$dir" | sed -n 's/.*javafx-jmods-\([0-9]*\).*/\1/p')
    if [ "$DIR_VER" -eq "$JAVA_MAJOR" ]; then
      JAVAFX_JMODS="$dir"
      break
    fi
  fi
done

if [ -z "$JAVAFX_JMODS" ]; then
  echo "ERROR: Could not find JavaFX jmods compatible with Java $JAVA_MAJOR"
  exit 1
fi

echo "Using JavaFX jmods at $JAVAFX_JMODS"
# --- Step 1: Build custom runtime ---
echo ">>> Building custom runtime image..."
jlink \
  --module-path $JMODS_PATH:$JAVAFX_JMODS \
  --add-modules $JAVA_MODULES \
  --output target/${APP_NAME}-runtime \
  --strip-debug \
  --compress=2 \
  --no-header-files \
  --no-man-pages

# --- Step 2: Package installer ---
echo ">>> Packaging $APP_NAME into a $PKG_TYPE installer..."
$JAVA_HOME/bin/jpackage \
  --name $APP_NAME \
  --input target \
  --main-jar $MAIN_JAR \
  --main-class $MAIN_CLASS \
  --type $PKG_TYPE \
  --icon $ICON_PATH \
  --runtime-image target/${APP_NAME}-runtime \
  --java-options "--enable-preview --enable-native-access=javafx.graphics"

echo ">>> Done! Find your installer in target/"
```
```

## Version 1 (Windows)

```powershell
jlink `
--module-path "$env:JAVA_HOME\jmods;D:\Programs\javafx-jmods\javafx-jmods-21.0.8" `
--add-modules java.base,java.logging,java.sql,java.naming,javafx.controls,javafx.fxml,javafx.media,jdk.zipfs,java.net.http,jdk.crypto.ec `
--output target/final-app-runtime-win





& "$env:JAVA_HOME/bin/jpackage.exe" `
--name LanguageLearningApp `
  --input target/ `
  --main-jar final_app-1.0-SNAPSHOT.jar `
  --main-class com.final_app.Main `
  --type msi `
  --icon src/main/resources/com/final_app/icons/appIcon_t.ico `
  --runtime-image target/final-app-runtime-win `
  --win-dir-chooser `
  --win-menu `
  --win-shortcut `
  --java-options "--enable-preview --enable-native-access=javafx.graphics"




```
