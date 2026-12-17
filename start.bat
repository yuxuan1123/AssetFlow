@echo off
chcp 936 >nul 2>&1
setlocal enabledelayedexpansion

:: ============================================================
::  asset-stock 一键启动脚本
::  后端 SpringBoot :8081  +  前端 Vite :8080
::  依赖：JDK17 / Maven / Node / MySQL(3306) / Redis(6379)
:: ============================================================

title asset-stock 一键启动

set "ROOT=%~dp0"
set "ROOT=%ROOT:~0,-1%"
set "BACK_DIR=%ROOT%\back"
set "FRONT_DIR=%ROOT%\front"

echo.
echo ============================================================
echo   asset-stock 资产出入库管理系统 - 一键启动
echo ============================================================
echo   项目目录: %ROOT%
echo.

:: ------------------------------------------------------------
:: 1. 环境检测
:: ------------------------------------------------------------
echo [1/5] 检测运行环境...

:: ---- 自动启动 MySQL / Redis ----
:: 默认尝试自动拉起；传 /nomysql 可跳过（排查问题时用）
:: 注意：net start 需要管理员权限，非管理员运行时会提示失败并继续
set "AUTO_SVC=1"
if /i "%~1"=="/nomysql" set "AUTO_SVC=0"

:: ---- JDK ----
set "JAVA_HOME="
set "JAVA_EXE="
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)
if not defined JAVA_EXE (
    :: 尝试本机 mise 安装的 JDK17
    if exist "D:\language\mise\data\installs\java\temurin-17.0.20+101\bin\java.exe" (
        set "JAVA_HOME=D:\language\mise\data\installs\java\temurin-17.0.20+101"
        set "JAVA_EXE=D:\language\mise\data\installs\java\temurin-17.0.20+101\bin\java.exe"
    )
)
if not defined JAVA_EXE (
    where java >nul 2>&1
    if !errorlevel! equ 0 set "JAVA_EXE=java"
)
if not defined JAVA_EXE (
    echo   [错误] 未找到 Java，请安装 JDK 17 或设置 JAVA_HOME
    goto :fail
)
:: 取版本号：for /f 直接内嵌带引号的 exe 路径会被 cmd 误拆参数，
:: 因此先重定向到临时文件，再 findstr 读取（兼容任意路径含空格）
set "JVER_FILE=%TEMP%\_asset_java_ver.txt"
"%JAVA_EXE%" -version >"%JVER_FILE%" 2>&1
for /f "tokens=3" %%v in ('findstr /i "version" "%JVER_FILE%"') do if not defined JAVA_VER set "JAVA_VER=%%~v"
del "%JVER_FILE%" >nul 2>&1
if not defined JAVA_VER set "JAVA_VER=(版本未知)"
echo   [OK] Java: !JAVA_VER!
:: ---- Maven ----
set "MVN_EXE="
if exist "%MAVEN_HOME%\bin\mvn.cmd" set "MVN_EXE=%MAVEN_HOME%\bin\mvn.cmd"
if not defined MVN_EXE (
    if exist "D:\language\mise\data\installs\maven\3.9.16\apache-maven-3.9.16\bin\mvn.cmd" (
        set "MVN_EXE=D:\language\mise\data\installs\maven\3.9.16\apache-maven-3.9.16\bin\mvn.cmd"
        set "MAVEN_HOME=D:\language\mise\data\installs\maven\3.9.16\apache-maven-3.9.16"
    )
)
if not defined MVN_EXE (
    where mvn >nul 2>&1
    if !errorlevel! equ 0 set "MVN_EXE=mvn.cmd"
)
if not defined MVN_EXE (
    echo   [错误] 未找到 Maven，请安装 Maven 或设置 MAVEN_HOME
    goto :fail
)
:: 把相对路径的 mvn.cmd 解析成绝对路径，避免 start /d 切换目录后找不到
if /i "!MVN_EXE!"=="mvn.cmd" (
    for /f "delims=" %%p in ('where mvn.cmd 2^>nul') do (
        if not defined MVN_ABS set "MVN_ABS=%%p"
    )
    if defined MVN_ABS set "MVN_EXE=!MVN_ABS!"
)
echo   [OK] Maven: !MVN_EXE!

:: ---- Node ----
set "NODE_EXE="
set "NPM_EXE="
if exist "C:\Users\%USERNAME%\.workbuddy-ai\binaries\node\versions\22.22.2-2\node.exe" (
    set "NODE_EXE=C:\Users\%USERNAME%\.workbuddy-ai\binaries\node\versions\22.22.2-2\node.exe"
    set "NPM_EXE=C:\Users\%USERNAME%\.workbuddy-ai\binaries\node\versions\22.22.2-2\npm.cmd"
)
if not defined NODE_EXE (
    where node >nul 2>&1
    if !errorlevel! equ 0 set "NODE_EXE=node"
)
if not defined NPM_EXE (
    where npm >nul 2>&1
    if !errorlevel! equ 0 set "NPM_EXE=npm.cmd"
)
if not defined NODE_EXE (
    echo   [错误] 未找到 Node.js，请安装 Node 18+
    goto :fail
)
set "NVER_FILE=%TEMP%\_asset_node_ver.txt"
"%NODE_EXE%" -v >"%NVER_FILE%" 2>&1
set /p "NODE_VER=" <"%NVER_FILE%"
del "%NVER_FILE%" >nul 2>&1
if not defined NODE_VER set "NODE_VER=(版本未知)"
echo   [OK] Node: !NODE_VER!

:: ------------------------------------------------------------
:: 2. 依赖服务检测（MySQL / Redis）
::    用 netstat 探测监听状态，未启动则尝试自动拉起
:: ------------------------------------------------------------
echo.
echo [2/5] 检测 MySQL 与 Redis...

set "MYSQL_OK=0"
set "REDIS_OK=0"

:: 本机免安装 MySQL / Redis 的位置（可用环境变量覆盖）
if not defined MYSQL_HOME set "MYSQL_HOME=D:\tools\mysql-8.0.29-winx64"
if not defined REDIS_HOME set "REDIS_HOME=D:\tools\redis"

call :check_port 3306
if "!PORT_STATE!"=="OPEN" set "MYSQL_OK=1"
call :check_port 6379
if "!PORT_STATE!"=="OPEN" set "REDIS_OK=1"

if "!MYSQL_OK!"=="0" (
    if "!AUTO_SVC!"=="1" call :try_start_mysql
)
if "!REDIS_OK!"=="0" (
    if "!AUTO_SVC!"=="1" call :try_start_redis
)

:: 等待 MySQL 端口就绪（初始化需要几秒，最多 30 秒）
if "!MYSQL_OK!"=="0" (
    set /a MW=0
    :wait_mysql_start
    call :check_port 3306
    if "!PORT_STATE!"=="OPEN" set "MYSQL_OK=1"
    if "!MYSQL_OK!"=="0" (
        set /a MW+=2
        if !MW! lss 30 (
            call :sleep 2
            goto :wait_mysql_start
        )
    )
)
if "!REDIS_OK!"=="0" (
    call :check_port 6379
    if "!PORT_STATE!"=="OPEN" set "REDIS_OK=1"
)

if "!MYSQL_OK!"=="1" (
    echo   [OK] MySQL 3306 已启动
) else (
    echo   [警告] MySQL 3306 未监听！后端将无法连接数据库
)
if "!REDIS_OK!"=="1" (
    echo   [OK] Redis 6379 已启动
) else (
    echo   [警告] Redis 6379 未监听！验证码/菜单缓存会失效
)

if "!MYSQL_OK!"=="0" (
    echo.
    set /p "CONT=  MySQL 未启动，仍要继续吗？(Y/N): "
    if /i not "!CONT!"=="Y" goto :fail
)

:: ------------------------------------------------------------
:: 3. 端口占用检测
:: ------------------------------------------------------------
echo.
echo [3/5] 检测端口占用 (8080 / 8081)...
set "BACK_RUNNING=0"
set "FRONT_RUNNING=0"

call :check_port 8080
set "P8080=!PORT_STATE!"
call :check_port 8081
set "P8081=!PORT_STATE!"

:: 端口已被监听说明服务已在运行：跳过启动，不要中止脚本
:: （旧版直接退出会导致后端没起来、页面全部 500）
if "!P8081!"=="OPEN" (
    set "BACK_RUNNING=1"
    echo   [跳过] 8081 已在监听，后端已在运行，不再重复启动
)
if "!P8080!"=="OPEN" (
    set "FRONT_RUNNING=1"
    echo   [跳过] 8080 已在监听，前端已在运行，不再重复启动
)
if "!BACK_RUNNING!"=="0" if "!FRONT_RUNNING!"=="0" echo   [OK] 8080 / 8081 均空闲

:: ------------------------------------------------------------
:: 4. 前端依赖检查
:: ------------------------------------------------------------
echo.
echo [4/5] 检查前端依赖...
if not exist "%FRONT_DIR%\node_modules" (
    echo   node_modules 不存在，正在安装依赖（首次较慢，请耐心等待）...
    pushd "%FRONT_DIR%"
    call "!NPM_EXE!" install
    if errorlevel 1 (
        popd
        echo   [错误] 前端依赖安装失败
        goto :fail
    )
    popd
    echo   [OK] 依赖安装完成
) else (
    echo   [OK] node_modules 已存在
)

:: ------------------------------------------------------------
:: 5. 启动后端 + 前端
:: ------------------------------------------------------------
echo.
echo [5/5] 启动服务...
echo.

:: 设置后端环境变量（用 ! 延迟展开，避免 setlocal 后取到旧值）
set "PATH=!JAVA_HOME!\bin;!PATH!"
if defined MAVEN_HOME set "PATH=!MAVEN_HOME!\bin;!PATH!"

:: ---- 启动后端（新窗口）----
if "!BACK_RUNNING!"=="1" goto :start_front
echo   启动后端 SpringBoot (端口 8081)...
start "asset-stock-backend" /d "%BACK_DIR%" cmd /k ""%MVN_EXE%" spring-boot:run"

:: 等待后端端口就绪（最多 90 秒）
echo   等待后端启动...
set /a WAIT=0
:wait_backend
call :sleep 2
set /a WAIT+=2
call :check_port 8081
if "!PORT_STATE!"=="OPEN" goto :backend_ready
if !WAIT! lss 90 goto :wait_backend
echo   [警告] 后端 90 秒内未就绪，请查看后端窗口日志
goto :start_front

:backend_ready
echo   [OK] 后端已就绪 (用时 !WAIT! 秒)

:start_front
:: ---- 启动前端（新窗口）----
if "!FRONT_RUNNING!"=="1" goto :done
echo   启动前端 Vite (端口 8080)...
start "asset-stock-frontend" /d "%FRONT_DIR%" cmd /k ""%NODE_EXE%" node_modules\vite\bin\vite.js"

:: 等待前端端口就绪
set /a WAIT=0
:wait_front
call :sleep 2
set /a WAIT+=2
call :check_port 8080
if "!PORT_STATE!"=="OPEN" goto :front_ready
if !WAIT! lss 60 goto :wait_front
echo   [警告] 前端 60 秒内未就绪，请查看前端窗口日志
goto :done

:front_ready
echo   [OK] 前端已就绪 (用时 !WAIT! 秒)

:done
echo.
echo ============================================================
echo   启动完成！
echo ------------------------------------------------------------
echo   前端地址: http://localhost:8080
echo   后端接口: http://localhost:8081/zyh
echo   接口文档: http://localhost:8081/swagger-ui.html
echo ------------------------------------------------------------
echo   默认账号: admin / 123456
echo   关闭服务: 直接关闭弹出的两个命令行窗口
echo ============================================================
echo.

:: 自动打开浏览器
call :sleep 2
start "" "http://localhost:8080"

echo 按任意键退出本窗口（不影响已启动的服务）...
pause >nul
exit /b 0

:fail
echo.
echo ============================================================
echo   启动中止，请根据上面的提示修复后重试
echo ============================================================
echo.
pause
exit /b 1

:: ============================================================
::  子程序：检测本机端口是否已被监听
::  用法：call :check_port 8080   ->  PORT_STATE=OPEN / CLOSED
::  说明：用 netstat + findstr 双重过滤。
::        只认 LISTENING 状态，避免被 TIME_WAIT / ESTABLISHED
::        的外连行误判为"端口占用"。
::        端口号带尾随空格匹配，避免 :808 误命中 :8080。
:: ============================================================
:check_port
set "PORT_STATE=CLOSED"
for /f "tokens=*" %%l in ('netstat -ano ^| findstr /c:":%1 " ^| findstr /c:"LISTENING"') do set "PORT_STATE=OPEN"
exit /b 0

:: ============================================================
::  子程序：尝试以 Windows 服务方式启动 MySQL
::  只对"已注册为服务"的 MySQL 有效，不装服务、不改配置
:: ============================================================
:: ============================================================
::  子程序：启动 MySQL
::  1) 优先用本机免安装版 MYSQL_HOME\bin\mysqld.exe + my.ini
::  2) 其次尝试 net start 常见服务名（需管理员权限）
:: ============================================================
:try_start_mysql
echo   尝试启动 MySQL...
set "MYSQL_SVC="
if exist "!MYSQL_HOME!\bin\mysqld.exe" (
    if exist "!MYSQL_HOME!\my.ini" (
        start "asset-stock-mysql" /min cmd /c ""!MYSQL_HOME!\bin\mysqld.exe" --defaults-file="!MYSQL_HOME!\my.ini" --console > "!MYSQL_HOME!\run.log" 2>&1"
        echo   [OK] 已拉起 MySQL: !MYSQL_HOME!
        exit /b 0
    )
)
:: 回退：按常见服务名尝试（MySQL80 / MySQL / MySQL57 / MySQL56 / MariaDB）
for %%s in (MySQL80 MySQL MySQL57 MySQL56 MariaDB) do (
    if not defined MYSQL_SVC (
        net start "%%s" >nul 2>&1
        if !errorlevel! equ 0 set "MYSQL_SVC=%%s"
    )
)
if defined MYSQL_SVC (
    echo   [OK] 已启动 MySQL 服务: !MYSQL_SVC!
) else (
    echo   [提示] 未能启动 MySQL，请手动启动数据库
)
exit /b 0

:: ============================================================
::  子程序：启动 Redis
::  1) 优先用 REDIS_HOME\redis-server.exe
::  2) 其次在常见安装目录 / PATH 中查找
:: ============================================================
:try_start_redis
echo   尝试启动 Redis...
set "REDIS_EXE="
if exist "!REDIS_HOME!\redis-server.exe" set "REDIS_EXE=!REDIS_HOME!\redis-server.exe"
if not defined REDIS_EXE (
    for %%d in (
        "C:\Program Files\Redis\redis-server.exe"
        "C:\Program Files (x86)\Redis\redis-server.exe"
        "D:\Redis\redis-server.exe"
        "C:\Redis\redis-server.exe"
    ) do (
        if not defined REDIS_EXE if exist "%%~d" set "REDIS_EXE=%%~d"
    )
)
if not defined REDIS_EXE (
    for /f "delims=" %%p in ('where redis-server 2^>nul') do (
        if not defined REDIS_EXE set "REDIS_EXE=%%p"
    )
)
if defined REDIS_EXE (
    for %%f in ("!REDIS_EXE!") do set "REDIS_DIR=%%~dpf"
    set "REDIS_CONF="
    if exist "!REDIS_DIR!redis.windows.conf" set "REDIS_CONF=!REDIS_DIR!redis.windows.conf"
    if defined REDIS_CONF (
        start "asset-stock-redis" /min cmd /c ""!REDIS_EXE!" "!REDIS_CONF!" > "!REDIS_DIR!redis.log" 2>&1"
    ) else (
        start "asset-stock-redis" /min cmd /c ""!REDIS_EXE!" > "!REDIS_DIR!redis.log" 2>&1"
    )
    echo   [OK] 已拉起 Redis: !REDIS_EXE!
) else (
    echo   [提示] 未找到 redis-server.exe，请手动启动 Redis
)
exit /b 0

:: ============================================================
::  子程序：等待指定秒数
::  用法：call :sleep 2
::  说明：用 ping 本机代替 timeout，避免 PATH 中 GNU timeout
::        （Git Bash 自带）抢先命中导致 "/t 不是合法时间间隔"。
:: ============================================================
:sleep
ping -n %1 127.0.0.1 >nul 2>&1
exit /b 0
