@echo off
rem 把服务器 服务器地址 上的 Ollama（11434 端口）转发到本机 127.0.0.1:11434。
rem 网站里的 app.properties 已经指向 127.0.0.1:11434，转发连上后不用改任何配置。
rem 断线后 30 秒自动重连，关闭这个窗口即停止转发。
title Ollama 端口转发
set SERVER=用户名@服务器地址
set PORT=22
set KEY=%USERPROFILE%\.ssh\id_rsa

:loop
echo [%date% %time%] 正在连接 %SERVER% ...
ssh -N -o BatchMode=yes -o ExitOnForwardFailure=yes -o ServerAliveInterval=30 -o ServerAliveCountMax=3 -i "%KEY%" -p %PORT% -L 127.0.0.1:11434:127.0.0.1:11434 %SERVER%
echo [%date% %time%] 连接断开，30 秒后重连。
timeout /t 30 /nobreak >nul
goto loop
