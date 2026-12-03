param([switch]$NoCleanup)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ProjectDir = Split-Path -Parent $PSScriptRoot
$UiDir      = Join-Path $ProjectDir 'gms-ui'
$Port       = 8787

function Test-Port([int]$Port, [int]$TimeoutMs = 600) {
    $tcp = New-Object System.Net.Sockets.TcpClient
    try {
        $iar = $tcp.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $iar.AsyncWaitHandle.WaitOne($TimeoutMs)) { return $false }
        $tcp.EndConnect($iar)
        return $true
    } catch {
        return $false
    } finally {
        $tcp.Close()
    }
}

if (-not (Test-Path $UiDir)) {
    Write-Host "[错误] 找不到前端目录: $UiDir" -ForegroundColor Red
    exit 1
}

Push-Location $UiDir
try {
    Write-Host '=== NojbMS管理后台 gms-ui 一键启动 ===' -ForegroundColor Cyan

    # 0. 启动前关闭旧的管理后台，避免 8787 端口占用
    if ($NoCleanup) {
        Write-Host '[OK] 已跳过旧端清理（-NoCleanup）' -ForegroundColor Yellow
    } else {
        $stopScript = Join-Path $PSScriptRoot 'stop-ui.ps1'
        if (Test-Path $stopScript) {
            Write-Host '[..] 关闭旧端（管理后台 8787）...'
            & $stopScript
            $end = (Get-Date).AddSeconds(15)
            while ((Get-Date) -lt $end -and (Test-Port $Port)) { Start-Sleep -Milliseconds 300 }
            if (Test-Port $Port) {
                $conn = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
                if ($conn) {
                    $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
                    $name = if ($proc) { $proc.ProcessName } else { '?' }
                    Write-Host ('      端口 ' + $Port + ' 被 PID ' + $conn.OwningProcess + ' (' + $name + ') 占用') -ForegroundColor Yellow
                }
                Write-Host ('[FAIL] 端口 ' + $Port + ' 未释放，无法启动管理后台') -ForegroundColor Red
                exit 1
            }
            Write-Host '[OK] 旧端已关闭，环境已清理' -ForegroundColor Green
        }
    }

    # 1. 检查 Node.js
    $node = Get-Command node -ErrorAction SilentlyContinue
    if (-not $node) {
        Write-Host '[错误] 未找到 Node.js，请先安装 Node.js 20 LTS 或更高版本。' -ForegroundColor Red
        Write-Host '       下载地址: https://nodejs.org/dist/v20.15.0/node-v20.15.0-x64.msi'
        exit 1
    }
    Write-Host ('[环境] Node.js ' + (& node -v)) -ForegroundColor Gray

    # 2. 选择包管理器（优先 yarn，其次 corepack yarn，最后尝试 npm 安装 yarn）
    $pm = @()
    if (Get-Command yarn -ErrorAction SilentlyContinue) {
        $pm = @('yarn')
    } elseif (Get-Command corepack -ErrorAction SilentlyContinue) {
        $pm = @('corepack', 'yarn')
    } else {
        Write-Host '[提示] 未找到 yarn，尝试通过 npm 全局安装 ...'
        & npm install -g yarn
        if ($LASTEXITCODE -ne 0) {
            Write-Host '[错误] yarn 安装失败，请手动执行: npm install -g yarn' -ForegroundColor Red
            exit 1
        }
        $pm = @('yarn')
    }

    # 3. 首次运行安装依赖
    $pmExe  = $pm[0]
    $pmArgs = @()
    if ($pm.Count -gt 1) { $pmArgs = @($pm[1..($pm.Count - 1)]) }

    if (-not (Test-Path (Join-Path $UiDir 'node_modules'))) {
        Write-Host '[1/2] 首次运行，正在安装依赖，请稍候 ...'
        & $pmExe @pmArgs install
        if ($LASTEXITCODE -ne 0) {
            Write-Host '[错误] 依赖安装失败，请检查网络后重试。' -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host '[1/2] 依赖已存在，跳过安装。'
    }

    # 4. 提示后端状态（8686 是管理 API，8484 是游戏登录口）
    $apiUp = Test-NetConnection -ComputerName 127.0.0.1 -Port 8686 -InformationLevel Quiet -WarningAction SilentlyContinue
    if (-not $apiUp) {
        $gameUp = Test-NetConnection -ComputerName 127.0.0.1 -Port 8484 -InformationLevel Quiet -WarningAction SilentlyContinue
        if ($gameUp) {
            Write-Host '[提示] 8484（游戏登录口）已就绪，但 8686（管理 API）未响应，请稍候或查看服务端日志。' -ForegroundColor Yellow
        } else {
            Write-Host '[提示] 未检测到服务端：8686（管理 API）无响应，登录可能失败。' -ForegroundColor Yellow
        }
    }

    # 5. 启动开发服务器
    Write-Host '[2/2] 正在启动开发服务器 ...'
    Write-Host '       后台地址: http://localhost:8787'
    Write-Host '       后端接口: http://localhost:8686'
    Write-Host '       首次启动或依赖变更后需预构建（约 1-3 分钟）；之后启动约 3-5 秒。'
    Write-Host '       按 Ctrl+C 可停止。'
    Write-Host ''
    & $pmExe @pmArgs dev
} finally {
    Pop-Location
}
