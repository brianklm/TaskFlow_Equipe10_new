$ErrorActionPreference = "Stop"

# Configuration isolee des tests de regression
$env:APP_ENV = "test"
$env:TASKFLOW_DONNEES = "data/taches.txt"
$env:TASKFLOW_EXPORTS = "exports"

if ([string]::IsNullOrWhiteSpace($env:RAPPORTS_CLE)) {
    throw "RAPPORTS_CLE doit etre fournie."
}

$Utf8NoBom = New-Object System.Text.UTF8Encoding($false)

$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$Scenarios = Join-Path $Root "verification\scenarios"
$References = Join-Path $Root "verification\references-v1.1.0"

$Temp = Join-Path ([System.IO.Path]::GetTempPath()) (
    "taskflow-" + [guid]::NewGuid().ToString()
)
$Build = Join-Path $Root "target/classes"

$failed = $false
$count = 0

New-Item -ItemType Directory -Path $Temp -Force | Out-Null

function Invoke-Program {
    param(
        [string]$FilePath,
        [string]$Arguments,
        [string]$InputText = "",
        [string]$WorkingDirectory
    )

    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = $FilePath
    $psi.Arguments = $Arguments
    $psi.WorkingDirectory = $WorkingDirectory
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.StandardOutputEncoding = $Utf8NoBom
    $psi.StandardErrorEncoding = $Utf8NoBom

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $psi

    [void]$process.Start()

    # Lire stdout et stderr en parallèle pour éviter un blocage potentiel
    $stdoutTask = $process.StandardOutput.ReadToEndAsync()
    $stderrTask = $process.StandardError.ReadToEndAsync()

    # Envoyer l'entrée au programme en UTF-8.
    $writer = New-Object System.IO.StreamWriter(
        $process.StandardInput.BaseStream,
        $Utf8NoBom
    )
    $writer.Write($InputText)
    $writer.Flush()
    $writer.Close()

    $process.WaitForExit()

    $stdout = $stdoutTask.Result
    $stderr = $stderrTask.Result
    $exitCode = $process.ExitCode

    $process.Dispose()

    return @{
        ExitCode = $exitCode
        Stdout   = $stdout
        Stderr   = $stderr
    }
}

function Normalize-Newlines {
    param([string]$Text)

    # Convertir CRLF et CR isolés en LF.
    return ($Text -replace "\r\n?", "`n")
}

try {
    $javac = Get-Command javac -ErrorAction SilentlyContinue
    $java = Get-Command java -ErrorAction SilentlyContinue

    if (-not $javac -or -not $java) {
        throw "Java (JDK) doit être installé et accessible dans PATH."
    }

    if (-not (Test-Path $Scenarios)) {
        throw "Dossier des scénarios introuvable : $Scenarios"
    }

    if (-not (Test-Path $References)) {
        throw "Dossier des références introuvable : $References"
    }

    Push-Location $Root
    try {
        & .\mvnw.cmd -B -ntp clean package org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath "-DincludeScope=runtime" "-Dmdep.outputFile=target/classpath.txt"

        if ($LASTEXITCODE -ne 0) {
            throw "Compilation Maven impossible."
        }
    }
    finally {
        Pop-Location
    }

    # Construire le classpath avec les dependances Maven.
    $ClasspathFile = Join-Path $Root "target/classpath.txt"

    if (-not (Test-Path $ClasspathFile)) {
        throw "Classpath Maven introuvable."
    }

    $Dependencies = [System.IO.File]::ReadAllText($ClasspathFile).Trim()
    $Classpath = $Build

    if ($Dependencies) {
        $Classpath = $Build + [System.IO.Path]::PathSeparator + $Dependencies
    }

    $ScenarioFiles = @(Get-ChildItem $Scenarios -Filter "*.txt")

    foreach ($scenario in $ScenarioFiles) {
        $name = $scenario.Name
        $reference = Join-Path $References $name
        $work = Join-Path $Temp ("work-" + $scenario.BaseName)

        New-Item -ItemType Directory -Path $work -Force | Out-Null

        if (-not (Test-Path $reference)) {
            Write-Host "[ABSENTE] Référence manquante : $name"
            $failed = $true
            continue
        }

        $scenarioText = [System.IO.File]::ReadAllText(
            $scenario.FullName,
            [System.Text.Encoding]::UTF8
        )

        if ($scenarioText -match "(?m)^### RESTART ###\r?$") {
            $parts = [regex]::Split(
                $scenarioText,
                "(?m)^### RESTART ###\r?\n"
            )

            $run1 = Invoke-Program `
                -FilePath $java.Source `
                -Arguments "-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp `"$Classpath`" taskflow.Main" `
                -InputText $parts[0] `
                -WorkingDirectory $work

            if ($run1.ExitCode -ne 0) {
                Write-Host "[ÉCHEC] Exécution interrompue : $name (avant redémarrage)"
                if ($run1.Stderr) {
                    Write-Host $run1.Stderr
                }
                $failed = $true
                continue
            }

            $run2 = Invoke-Program `
                -FilePath $java.Source `
                -Arguments "-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp `"$Classpath`" taskflow.Main" `
                -InputText $parts[1] `
                -WorkingDirectory $work

            if ($run2.ExitCode -ne 0) {
                Write-Host "[ÉCHEC] Exécution interrompue : $name (après redémarrage)"
                if ($run2.Stderr) {
                    Write-Host $run2.Stderr
                }
                $failed = $true
                continue
            }

            $actualText = $run1.Stdout + $run2.Stdout
        }
        else {
            $run = Invoke-Program `
                -FilePath $java.Source `
                -Arguments "-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp `"$Classpath`" taskflow.Main" `
                -InputText $scenarioText `
                -WorkingDirectory $work

            if ($run.ExitCode -ne 0) {
                Write-Host "[ÉCHEC] Exécution interrompue : $name"
                if ($run.Stderr) {
                    Write-Host $run.Stderr
                }
                $failed = $true
                continue
            }

            $actualText = $run.Stdout
        }

        $actual = Join-Path $Temp $name
        [System.IO.File]::WriteAllText($actual, $actualText, $Utf8NoBom)

        $expectedText = [System.IO.File]::ReadAllText(
            $reference,
            [System.Text.Encoding]::UTF8
        )

        $normalizedExpected = Normalize-Newlines $expectedText
        $normalizedActual = Normalize-Newlines $actualText

        $count++

        if ($normalizedExpected -ceq $normalizedActual) {
            Write-Host "[RÉUSSI] $name"
        }
        else {
            Write-Host "[ÉCHEC] $name — différence détectée"
            Write-Host "  Référence      : $reference"
            Write-Host "  Sortie obtenue : $actual"
            $failed = $true
        }
    }

    if ($ScenarioFiles.Count -eq 0) {
        throw "Aucun scénario .txt trouvé dans $Scenarios."
    }
}
catch {
    Write-Host "ERREUR : $($_.Exception.Message)"
    $failed = $true
}
finally {
    Write-Host ""
    Write-Host "$count scénario(s) exécuté(s)."

    if (-not $failed) {
        Write-Host "Tous les scénarios correspondent aux références."
        if (Test-Path $Temp) {
            Remove-Item $Temp -Recurse -Force
        }
    }
    else {
        Write-Host "Au moins un scénario a échoué."
        Write-Host "Fichiers temporaires conservés pour le débogage : $Temp"
    }
}

if ($failed) {
    exit 1
}
