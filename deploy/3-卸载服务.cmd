@echo off
rem 停止并删除 CareerMatch 服务。必须以管理员身份运行。D:\CareerMatchServer 文件夹保留，可手动删除。

net session >nul 2>&1
if errorlevel 1 (
    echo 请右键本文件，选择“以管理员身份运行”。
    pause
    exit /b 1
)

set "JAVA_HOME=D:\java"
set "CATALINA_HOME=D:\apache-tomcat-11.0.25-windows-x64\apache-tomcat-11.0.25"
set "CATALINA_BASE=D:\CareerMatchServer"

net stop CareerMatch
call "%CATALINA_HOME%\bin\service.bat" remove CareerMatch
netsh advfirewall firewall delete rule name="CareerMatch 8088" >nul
echo 已卸载。
pause
