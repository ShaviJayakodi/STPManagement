@echo off
echo Photography & Wedding Car Hire Management System - Build Fix Script
echo =================================================================

echo Step 1: Cleaning project...
if exist target rmdir /s /q target
if exist .idea\compiler.xml del .idea\compiler.xml
if exist .idea\modules.xml del .idea\modules.xml

echo Step 2: Maven installation check...
where mvn >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo WARNING: Maven not found in PATH
    echo Please install Maven or use your IDE's embedded Maven
    echo Download from: https://maven.apache.org/download.cgi
    pause
    goto :IDE_REFRESH
)

echo Step 3: Maven clean and dependency download...
call mvn clean
call mvn dependency:resolve
call mvn compile

:IDE_REFRESH
echo Step 4: IDE refresh instructions...
echo =================================
echo For IntelliJ IDEA:
echo 1. File → Reload Gradle/Maven Projects
echo 2. File → Invalidate Caches and Restart
echo 3. Right-click pom.xml → Maven → Reload project
echo.
echo For Eclipse:
echo 1. Right-click project → Maven → Reload Projects
echo 2. Project → Clean → Clean all projects
echo 3. Right-click project → Refresh
echo.
echo For VS Code:
echo 1. Ctrl+Shift+P → Java: Reload Projects
echo 2. Restart VS Code completely
echo.

echo Step 5: Verify build success...
echo Check that these imports work in your IDE:
echo - import jakarta.validation.constraints.NotBlank;
echo - import jakarta.validation.constraints.Email;
echo - import jakarta.validation.constraints.Size;
echo.

echo Build fix script completed!
pause
