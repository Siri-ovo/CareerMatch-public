@echo off
rem ============================================================
rem  把 CareerMatch 注册成 Windows 服务，开机自动运行，不用再打开 IDEA。
rem  只需运行一次。必须右键本文件，选择“以管理员身份运行”。
rem  访问地址：http://localhost:8088/CareerMatch/
rem ============================================================

net session >nul 2>&1
if errorlevel 1 (
    echo 请右键本文件，选择“以管理员身份运行”。
    pause
    exit /b 1
)

set "JAVA_HOME=D:\java"
set "CATALINA_HOME=D:\apache-tomcat-11.0.25-windows-x64\apache-tomcat-11.0.25"
set "CATALINA_BASE=D:\CareerMatchServer"

echo [1/4] 复制最新的 war 包
copy /y "%~dp0..\target\CareerMatch.war" "%CATALINA_BASE%\webapps\CareerMatch.war" >nul
if errorlevel 1 (
    echo 找不到 target\CareerMatch.war，请先在 IDEA 中执行 Maven 的 package。
    pause
    exit /b 1
)

echo [2/4] 注册服务 CareerMatch
call "%CATALINA_HOME%\bin\service.bat" install CareerMatch

echo [3/4] 设置开机自动启动，并在 MySQL 启动之后再启动
sc config CareerMatch start= auto >nul
sc config CareerMatch depend= MySQL80 >nul

echo [4/4] 允许同一局域网的电脑访问 8088 端口
netsh advfirewall firewall add rule name="CareerMatch 8088" dir=in action=allow protocol=TCP localport=8088 >nul

net start CareerMatch
echo.
echo 完成。本机访问：http://localhost:8088/CareerMatch/
echo 同一网络的其他电脑：http://本机IP:8088/CareerMatch/
pause
