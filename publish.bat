@echo off
echo Starting publish process...

REM Run the Gradle build
echo Running gradlew build...
call gradlew build

REM Check if build was successful
if %ERRORLEVEL% NEQ 0 (
    echo Build failed! Exiting...
    pause
    exit /b 1
)

echo Build completed successfully!

REM Set the source and destination paths
REM Get the full path of the source file based on the script's directory
set "SCRIPT_DIR=%~dp0"
set "SOURCE_FILE=%SCRIPT_DIR%build\libs\oa-1.0.0.jar"
set DEST_FOLDER=A:\Games\Minecraft\Modrinth\profiles\OA\mods

REM Create destination folder if it doesn't exist
if not exist "%DEST_FOLDER%" (
    echo Creating destination folder: %DEST_FOLDER%
    mkdir "%DEST_FOLDER%"
)

REM Copy the built JAR file
echo Copying %SOURCE_FILE% to %DEST_FOLDER%...
copy "%SOURCE_FILE%" "%DEST_FOLDER%"

REM Check if copy was successful
if %ERRORLEVEL% EQU 0 (
    echo File copied successfully!
    
    REM Show Windows notification
    powershell -Command "Add-Type -AssemblyName System.Windows.Forms; [System.Windows.Forms.MessageBox]::Show('Mod published successfully!', 'Publish Complete', [System.Windows.Forms.MessageBoxButtons]::OK, [System.Windows.Forms.MessageBoxIcon]::Information)"
) else (
    echo Failed to copy file!
    
    REM Show error notification
    powershell -Command "Add-Type -AssemblyName System.Windows.Forms; [System.Windows.Forms.MessageBox]::Show('Failed to publish mod!', 'Publish Failed', [System.Windows.Forms.MessageBoxButtons]::OK, [System.Windows.Forms.MessageBoxIcon]::Error)"
    pause
    exit /b 1
)

echo Publish process completed!
exit