@echo off
rem Compile all java sources into out directory then run in a new cmd window










start "Legends" cmd /k "java -cp out legends.Main")  exit /b %errorlevel%  pause  echo Compilation failed.if %errorlevel% neq 0 (javac -d out @sources.txt(for /R %%f in (*.java) do @echo %%f) > sources.txt@echo Generating sources list...nif exist out rd /s /q out
nmd out 2>nul || mkdir out
nrem Create sources list