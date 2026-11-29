$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectRoot

$python = Get-Command py -ErrorAction SilentlyContinue
if (-not $python) {
    throw "Python Launcher (py) was not found. Install Python and the project requirements first."
}
$pythonExecutable = (& $python.Source -c "import sys; print(sys.executable)").Trim()

$maven = Get-Command mvn -ErrorAction SilentlyContinue
$mavenCommand = if ($maven) { $maven.Source } else { "C:\Tools\apache-maven-3.9.11\bin\mvn.cmd" }
if (-not (Test-Path -LiteralPath $mavenCommand)) {
    throw "Maven was not found. Install Maven or add its bin folder to PATH."
}

$flask = $null
$startedService = $false
$portOpen = Test-NetConnection -ComputerName "127.0.0.1" -Port 5000 -InformationLevel Quiet -WarningAction SilentlyContinue
$detectorStatus = & curl.exe --noproxy "*" --silent --output NUL --write-out "%{http_code}" --max-time 2 "http://127.0.0.1:5000/detect"
$detectorAlreadyRunning = ($LASTEXITCODE -eq 0 -and $detectorStatus -eq "405")

if ($detectorAlreadyRunning) {
    Write-Host "Using the detection service already running on port 5000."
} elseif ($portOpen) {
    throw "Port 5000 is already in use by a service that is not KusinaVision."
} else {
    Write-Host "Starting the local ingredient detector..."
    $flask = Start-Process -FilePath $pythonExecutable -ArgumentList "app.py" -WorkingDirectory $projectRoot -PassThru
    $startedService = $true
}

try {
    if ($startedService) {
        $ready = $false
        for ($attempt = 0; $attempt -lt 30; $attempt++) {
            if ($flask.HasExited) {
                throw "The detection service stopped during startup."
            }
            $detectorStatus = & curl.exe --noproxy "*" --silent --output NUL --write-out "%{http_code}" --max-time 2 "http://127.0.0.1:5000/detect"
            if ($LASTEXITCODE -eq 0 -and $detectorStatus -eq "405") {
                $ready = $true
                break
            }
            Start-Sleep -Seconds 1
        }

        if (-not $ready) {
            throw "The detection service did not start on http://127.0.0.1:5000."
        }
    }

    Write-Host "Starting the KusinaVision desktop app..."
    & $mavenCommand exec:java
}
finally {
    if ($startedService -and $flask -and -not $flask.HasExited) {
        Stop-Process -Id $flask.Id -Force
    }
}
