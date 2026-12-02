@echo off
rem ============================================================
rem  修改代码后运行本文件：重新打包，再把 war 包复制给服务。
rem  Tomcat 发现 war 包变了会自动重新部署，不用重启服务，也不需要管理员权限。
rem ============================================================

cd /d "%~dp0.."
echo [1/2] 打包
call "D:\apache-maven-3.9.16-bin\apache-maven-3.9.16\bin\mvn.cmd" -q -o package
if errorlevel 1 (
    echo 打包失败，请看上面的错误信息。
    pause
    exit /b 1
)

echo [2/2] 复制到服务目录
copy /y "target\CareerMatch.war" "D:\CareerMatchServer\webapps\CareerMatch.war" >nul
echo 完成。约 10 秒后刷新 http://localhost:8088/CareerMatch/ 即可看到新版本。
pause
