# Executa o Maven Wrapper sem precisar do comando "mvn" no PATH.
# Uso (na pasta do projeto agendamento-oral-sg):
#   .\run.ps1 spring-boot:run

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

function Load-DotEnv {
    $envFile = Join-Path $PSScriptRoot ".env"
    if (-not (Test-Path $envFile)) {
        return
    }
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if (-not $line -or $line.StartsWith("#")) {
            return
        }
        $parts = $line -split "=", 2
        if ($parts.Count -ne 2) {
            return
        }
        $name = $parts[0].Trim()
        $value = $parts[1].Trim().Trim('"').Trim("'")
        if ($name) {
            [System.Environment]::SetEnvironmentVariable($name, $value, "Process")
        }
    }
}

function Resolve-JavaHome {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
        return $env:JAVA_HOME
    }
    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if (-not $javaCmd -or -not $javaCmd.Source) {
        return $null
    }
    $exe = $javaCmd.Source
    $bin = Split-Path $exe -Parent
    if ($bin -match '[\\/]bin$') {
        return (Split-Path $bin -Parent)
    }
    $text = (cmd /c "`"$exe`" -XshowSettings:properties -version 2>&1") -join "`n"
    if ($text -match 'java\.home = (.+)') {
        return $matches[1].Trim()
    }
    return $null
}

$jh = Resolve-JavaHome
if (-not $jh) {
    Write-Host "Nao foi possivel localizar o JDK. Instale um JDK ou defina JAVA_HOME manualmente." -ForegroundColor Yellow
    exit 1
}
$env:JAVA_HOME = $jh
Write-Host "Usando JAVA_HOME=$env:JAVA_HOME"
Load-DotEnv

# Reduz avisos do Maven/Jansi em JDK 24+.
if (-not $env:MAVEN_OPTS) {
    $env:MAVEN_OPTS = "--enable-native-access=ALL-UNNAMED"
}

# Evita que avisos do Java 24+ no stderr interrompam o script no PowerShell.
$prevEa = $ErrorActionPreference
$ErrorActionPreference = "Continue"
& "$PSScriptRoot\mvnw.cmd" @args
$code = $LASTEXITCODE
$ErrorActionPreference = $prevEa
exit $code
