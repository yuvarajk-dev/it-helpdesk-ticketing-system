@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.3.2
@REM
@REM Optional ENV vars
@REM   MVNW_REPOURL - repo url base for downloading maven distribution
@REM   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
@REM   MVNW_VERBOSE - true: enable verbose log; others: silence the output
@REM ----------------------------------------------------------------------------

@REM Begin all-encompassing @echo off
@echo off
@REM Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set ERROR_CODE=0

@REM To isolate internal variables from possible post scripts, we use another setlocal
if "%OS%"=="Windows_NT" @setlocal

@REM ==== START VALIDATION ====
if NOT "%JAVA_HOME%"=="" goto OkJHome

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
echo.
goto error

:OkJHome
if exist "%JAVA_HOME%\bin\java.exe" goto init

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
echo.
goto error

@REM ==== END VALIDATION ====

:init

@REM Find the project base dir, i.e. the directory that contains the folder ".mvn".
@REM, usually the Maven project directory or super-project directory.
set MAVEN_PROJECTBASEDIR=%MAVEN_BASEDIR%
IF NOT "%MAVEN_PROJECTBASEDIR%"=="" goto endDetectBaseDir

set EXEC_DIR=%CD%
set WDIR=%EXEC_DIR%
:findBaseDir
IF EXIST "%WDIR%"\.mvn goto baseDirFound
cd ..
IF "%WDIR%"=="%CD%" goto baseDirNotFound
set WDIR=%CD%
goto findBaseDir

:baseDirFound
set MAVEN_PROJECTBASEDIR=%WDIR%
cd "%EXEC_DIR%"
goto endDetectBaseDir

:baseDirNotFound
set MAVEN_PROJECTBASEDIR=%EXEC_DIR%
cd "%EXEC_DIR%"

:endDetectBaseDir

IF NOT EXIST "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties" goto noWrapperProperties

@REM Read properties file
setlocal EnableDelayedExpansion
set WRAPPER_DIST_URL=
for /F "usebackq tokens=1,2 delims==" %%A in ("%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties") do (
    if "%%A"=="distributionUrl" set WRAPPER_DIST_URL=%%B
)

@REM Download maven distribution if not available
set WRAPPER_DIR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper
set MAVEN_ZIP=%WRAPPER_DIR%\maven-dist.zip

@REM Determine Maven home from distribution URL
for %%i in ("%WRAPPER_DIST_URL%") do set MAVEN_DIST_NAME=%%~ni
set MAVEN_HOME_DIR=%WRAPPER_DIR%\%MAVEN_DIST_NAME%

if exist "%MAVEN_HOME_DIR%\bin\mvn.cmd" goto runMaven

echo Downloading Maven from %WRAPPER_DIST_URL%...

@REM Use PowerShell to download
powershell -Command "& { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%WRAPPER_DIST_URL%' -OutFile '%MAVEN_ZIP%' }"

if not exist "%MAVEN_ZIP%" (
    echo ERROR: Failed to download Maven distribution.
    goto error
)

echo Extracting Maven...
powershell -Command "& { Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%WRAPPER_DIR%' -Force }"

del "%MAVEN_ZIP%" 2>NUL

if not exist "%MAVEN_HOME_DIR%\bin\mvn.cmd" (
    echo ERROR: Failed to extract Maven distribution.
    goto error
)

:runMaven
set MAVEN_CMD="%MAVEN_HOME_DIR%\bin\mvn.cmd"

@REM Provide a "standardized" way to retrieve the CLI args that will
@REM work with both Windows and non-Windows executions.
set MAVEN_CMD_LINE_ARGS=%*

%MAVEN_CMD% %MAVEN_CMD_LINE_ARGS%
if ERRORLEVEL 1 goto error
goto end

:noWrapperProperties
echo ERROR: Could not find .mvn\wrapper\maven-wrapper.properties
goto error

:error
set ERROR_CODE=1

:end
@endlocal & set ERROR_CODE=%ERROR_CODE%

if "%OS%"=="Windows_NT" @endlocal

cmd /C exit /B %ERROR_CODE%
