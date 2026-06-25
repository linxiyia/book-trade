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

@REM Begin all REM lines with '@' in case MAVEN_BATCH_ECHO is 'on'
@echo off
@REM set title of command window
title %0
@REM enable echoing by setting MAVEN_BATCH_ECHO to 'on'
@if "%MAVEN_BATCH_ECHO%" == "on"  echo %MAVEN_BATCH_ECHO%

@REM set %HOME% to equivalent of $HOME
if "%HOME%" == "" (set "HOME=%HOMEDRIVE%%HOMEPATH%")

@REM Execute a user defined script before this one
if exist "%HOME%\mavenrc_pre.cmd" call "%HOME%\mavenrc_pre.cmd"

set "ERROR_CODE=0"

@REM set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" @setlocal
if "%OS%"=="WINNT" @setlocal

set "DIRNAME=%~dp0"
if "%DIRNAME%" == "" set DIRNAME=.
set "APP_BASE_NAME=%~n0"
set "APP_HOME=%DIRNAME%"

@REM Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

set "WRAPPER_JAR=%APP_HOME%\.mvn\wrapper\maven-wrapper.jar"

@REM Validate Maven wrapper exists
if not exist "%WRAPPER_JAR%" (
    echo ERROR: Maven wrapper JAR not found at %WRAPPER_JAR%
    exit /b 1
)

@REM Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome
set "JAVA_EXE=java"
%JAVA_EXE% -version >NUL 2>&1
if "%ERRORLEVEL%" == "0" goto execute
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
exit /b 1

:findJavaFromJavaHome
set "JAVA_HOME=%JAVA_HOME:"=%"
set "JAVA_EXE=%JAVA_HOME%/bin/java.exe"

if exist "%JAVA_EXE%" goto execute
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
exit /b 1

:execute
@REM Setup the command line
set "CLASSWORLDS_LAUNCHER=org.codehaus.plexus.classworlds.launcher.Launcher"
set "MAVEN_CMD_LINE_ARGS=%*"

@REM Use the Maven wrapper to download and run Maven
"%JAVA_EXE%" ^
  %MAVEN_OPTS% ^
  -classpath "%WRAPPER_JAR%" ^
  "-Dmaven.home=%APP_HOME%\.mvn\wrapper" ^
  "-Dmaven.multiModuleProjectDirectory=%APP_HOME%" ^
  "-Dclassworlds.conf=%APP_HOME%\.mvn\wrapper\maven-wrapper.properties" ^
  %CLASSWORLDS_LAUNCHER% ^
  %MAVEN_CMD_LINE_ARGS%

if "%ERRORLEVEL%"=="0" goto mainEnd
exit /b 1

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
