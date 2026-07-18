@echo off
setlocal
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot"
set "PATH=%JAVA_HOME%\bin;C:\Users\91939\Downloads\apache-maven-3.9.16-bin (1)\apache-maven-3.9.16\bin;%PATH%"
cd /d "C:\Users\91939\OneDrive\Desktop\Attendwise1\backend\backend"
call "C:\Users\91939\Downloads\apache-maven-3.9.16-bin (1)\apache-maven-3.9.16\bin\mvn.cmd" -DskipTests spring-boot:run
