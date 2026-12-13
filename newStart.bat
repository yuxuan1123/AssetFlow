@echo off
chcp 936 >nul 2>&1
setlocal enabledelayedexpansion
title AssetFlow 一键启动（本机环境）

:: ============================================================
::  AssetFlow 一键启动脚本 - 针对本机环境定制
::  1. 不需要管理员权限：MySQL 用独立实例，不依赖系统服务
::  2. 幂等：端口已在监听的服务会跳过，不会重复启动
::  3. 各服务在最小化的独立窗口中运行，关闭本窗口不影响服务
::  4. 日志：点开任务栏对应窗口查看
:: ============================================================

set "ROOT=D:\Project\JavaProject\thesis\AssetFlow"
set "RUNTIME=D:\Project\JavaProject\thesis\.runtime"
set "BACK_DIR=%ROOT%\back"
set "FRONT_DIR=%ROOT%\front"

set "JAVA_HOME=D:\LanguageTool\Java\JDK17"
set "MAVEN_HOME=D:\LanguageTool\Maven\apache-maven-3.9.6"
set "MVN_EXE=%MAVEN_HOME%\bin\mvn.cmd"
set "MVN_SETTINGS=%RUNTIME%\settings.xml"
set "NODE_EXE=D:\LanguageTool\nodejs\node.exe"

set "MYSQLD=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe"
set "MYINI=%RUNTIME%\my.ini"
set "REDIS_DIR=D:\LanguageTool\redis"
set "REDIS_EXE=%REDIS_DIR%\redis-server.exe"
set "REDIS_CONF=%REDIS_DIR%\redis.windows.conf"

echo.
echo ============================================================
echo   AssetFlow 资产管理系统 - 一键启动（本机环境）
echo ============================================================
echo   项目目录: %ROOT%
echo.

:: ------------------------------------------------------------
:: 1. 环境自检
:: ------------------------------------------------------------
echo [1/5] 检查运行环境...

set "MISSING=0"
call :need_file "%JAVA_HOME%\bin\java.exe" "JDK 17"
call :need_file "%MVN_EXE%" "Maven"
call :need_file "%NODE_EXE%" "Node.js"
call :need_file "%MYSQLD%" "MySQL 8"
call :need_file "%MYINI%" "MySQL 配置文件"
call :need_file "%REDIS_EXE%" "Redis"
call :need_file "%REDIS_CONF%" "Redis 配置文件"
call :need_file "%MVN_SETTINGS%" "Maven 镜像配置"
call :need_dir "%FRONT_DIR%\node_modules" "前端依赖目录"
if "!MISSING!"=="1" goto :fail
echo   [OK] 依赖全部就位

:: ------------------------------------------------------------
:: 2. MySQL (3306)
:: ------------------------------------------------------------
echo.
echo [2/5] 检查 MySQL (3306)...
call :check_port 3306
if "!PORT_STATE!"=="OPEN" (
    echo   [跳过] 3306 已在监听
) else (
    echo   启动独立 MySQL 实例...
    start "assetflow-mysql" /min cmd /k ""%MYSQLD%" --defaults-file="%MYINI%" --console"
    call :wait_port 3306 60
    if errorlevel 1 (
        echo   [错误] MySQL 60 秒内未就绪，请查看 assetflow-mysql 窗口
        goto :fail
    )
    echo   [OK] MySQL 已就绪
)

:: ------------------------------------------------------------
:: 3. Redis (6379)
:: ------------------------------------------------------------
echo.
echo [3/5] 检查 Redis (6379)...
call :check_port 6379
if "!PORT_STATE!"=="OPEN" (
    echo   [跳过] 6379 已在监听
) else (
    echo   启动 Redis...
    start "assetflow-redis" /min /d "%REDIS_DIR%" cmd /k ""%REDIS_EXE%" "%REDIS_CONF%""
    call :wait_port 6379 30
    if errorlevel 1 (
        echo   [错误] Redis 30 秒内未就绪，请查看 assetflow-redis 窗口
        goto :fail
    )
    echo   [OK] Redis 已就绪
)

:: ------------------------------------------------------------
:: 4. 后端 SpringBoot (8081)
:: ------------------------------------------------------------
echo.
echo [4/5] 启动后端 SpringBoot (8081)...
call :check_port 8081
if "!PORT_STATE!"=="OPEN" (
    echo   [跳过] 8081 已在监听
) else (
    set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
    start "assetflow-backend" /min /d "%BACK_DIR%" cmd /k ""%MVN_EXE%" -s "%MVN_SETTINGS%" -DskipTests spring-boot:run"
    echo   等待后端就绪（首次编译可能较慢）...
    call :wait_port 8081 180
    if errorlevel 1 (
        echo   [错误] 后端 180 秒内未就绪，请查看 assetflow-backend 窗口
        goto :fail
    )
    echo   [OK] 后端已就绪
)

:: ------------------------------------------------------------
:: 5. 前端 Vite (8080)
:: ------------------------------------------------------------
echo.
echo [5/5] 启动前端 Vite (8080)...
call :check_port 8080
if "!PORT_STATE!"=="OPEN" (
    echo   [跳过] 8080 已在监听
) else (
    start "assetflow-frontend" /min /d "%FRONT_DIR%" cmd /k ""%NODE_EXE%" node_modules\vite\bin\vite.js --host 127.0.0.1 --port 8080"
    call :wait_port 8080 60
    if errorlevel 1 (
        echo   [错误] 前端 60 秒内未就绪，请查看 assetflow-frontend 窗口
        goto :fail
    )
    echo   [OK] 前端已就绪
)

echo.
echo ============================================================
echo   启动完成
echo ------------------------------------------------------------
echo   前端地址: http://127.0.0.1:8080
echo   后端接口: http://127.0.0.1:8081/zyh
echo   登录账号: admin / 123456
echo   停止服务: 直接关闭对应的四个最小化窗口
echo ============================================================
echo.
start "" "http://127.0.0.1:8080"
echo.
echo   按任意键关闭本窗口（四个服务在独立窗口继续运行）...
pause >nul
exit /b 0

:: ============================================================
:: 子程序：检查文件是否存在
:: ============================================================
:need_file
if not exist "%~1" (
    echo   [缺失] %~2 - %~1
    set "MISSING=1"
)
exit /b 0

:need_dir
if not exist "%~1" (
    echo   [缺失] %~2 - %~1
    set "MISSING=1"
)
exit /b 0

:: ============================================================
:: 子程序：检测端口监听状态
:: 用法：call :check_port 8080  -> PORT_STATE=OPEN / CLOSED
:: 必须二次过滤 LISTENING，避免 TIME_WAIT 外连行误判
:: ============================================================
:check_port
set "PORT_STATE=CLOSED"
for /f "tokens=*" %%l in ('netstat -ano ^| findstr /c:":%1 " ^| findstr /c:"LISTENING"') do set "PORT_STATE=OPEN"
exit /b 0

:: ============================================================
:: 子程序：等待端口就绪
:: 用法：call :wait_port 8081 180  -> errorlevel 0 成功 / 1 超时
:: ============================================================
:wait_port
set /a AF_WAIT=0
:wait_port_loop
call :sleep 3
set /a AF_WAIT+=2
call :check_port %1
if "!PORT_STATE!"=="OPEN" exit /b 0
if !AF_WAIT! GEQ %2 exit /b 1
goto :wait_port_loop

:: ============================================================
:: 子程序：延迟约 N 秒（用 ping 实现，避免 timeout 被 Git Bash 抢占）
:: ============================================================
:sleep
ping -n %1 127.0.0.1 >nul 2>&1
exit /b 0

:fail
echo.
echo ============================================================
echo   启动失败：请按上面的提示处理后重试
echo ============================================================
echo.
pause
exit /b 1
