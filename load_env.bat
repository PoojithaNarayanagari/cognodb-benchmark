@echo off 
echo ?? Loading environment variables from .env... 
echo. 
for /f "usebackq delims=" %%a in (.env) do set %%a 
echo. 
echo ? Environment variables loaded! 
echo. 
echo COGNO_URI: %bolt+s://your-instance.databases.cognodb.cloud% 
echo COGNO_USER: %cognodb% 
echo. 
pause 
