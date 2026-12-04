# Issue 23 – Validation de l'export Excel avec le JAR autonome (scénario S8)
# + vérification des messages console (US-E2, US-E3, US-E4).
#
# À placer dans verification\ puis lancer depuis la racine du projet,
# dans le terminal PowerShell de VS Code :
#   powershell -ExecutionPolicy Bypass -File .\verification\valider-export-jar.ps1

$ErrorActionPreference = "Continue"
$Utf8 = New-Object System.Text.UTF8Encoding($false)

$Root    = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$Preuves = Join-Path $Root "target\preuves-issue23"
$Isole   = Join-Path ([System.IO.Path]::GetTempPath()) ("taskflow-jar-" + [guid]::NewGuid().ToString().Substring(0, 8))
$Resume  = Join-Path $Preuves "S8_resume.txt"
$echecs  = 0

function Ecrire([string]$texte, [string]$couleur = "Gray") {
    Write-Host $texte -ForegroundColor $couleur
    Add-Content -Path $Resume -Value $texte -Encoding UTF8
}

function Verifier([bool]$condition, [string]$libelle) {
    if ($condition) { Ecrire "  [OK]    $libelle" "Green" }
    else            { Ecrire "  [ECHEC] $libelle" "Red"; $script:echecs++ }
}

# Lance le JAR avec une entrée clavier simulée, depuis un dossier vide (liste vide au départ).
function Lancer-Jar([string]$nom, [string]$entree) {
    $travail = Join-Path $Isole $nom
    New-Item -ItemType Directory -Force -Path $travail | Out-Null

    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = (Get-Command java).Source
    $psi.Arguments = "-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar `"$($script:JarIsole)`""
    $psi.WorkingDirectory = $travail
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.StandardOutputEncoding = $Utf8
    $psi.StandardErrorEncoding = $Utf8

    $p = [System.Diagnostics.Process]::Start($psi)
    $out = $p.StandardOutput.ReadToEndAsync()
    $err = $p.StandardError.ReadToEndAsync()
    $w = New-Object System.IO.StreamWriter($p.StandardInput.BaseStream, $Utf8)
    $w.Write($entree.Replace("`r`n", "`n"))
    $w.Close()
    $p.WaitForExit()

    $console = $out.Result + $err.Result
    [System.IO.File]::WriteAllText((Join-Path $Preuves "S8_$nom`_console.txt"), $console, $Utf8)
    $log = Join-Path $travail "logs\taskflow.log"
    if (Test-Path $log) { Copy-Item $log (Join-Path $Preuves "S8_$nom`_taskflow.log") -Force }

    return @{ Console = $console; Dossier = $travail; Code = $p.ExitCode }
}

# --------------------------------------------------------------------------
# 1. Construction (le « clean » vide target\ : le dossier de preuves est créé APRÈS)
Write-Host "`n--- 1. Construction du JAR autonome (mvnw clean package, tests JUnit inclus) ---" -ForegroundColor Cyan
Push-Location $Root
& .\mvnw.cmd -B -ntp clean package
$codeMaven = $LASTEXITCODE
Pop-Location

New-Item -ItemType Directory -Force -Path $Preuves | Out-Null
Set-Content -Path $Resume -Value "=== Issue 23 – S8 JAR autonome – $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') ===" -Encoding UTF8
Ecrire ("Java : " + ((cmd /c "java -version 2>&1" | Select-Object -First 1) -join ""))
Verifier ($codeMaven -eq 0) "Construction Maven réussie (tests JUnit S1 à S7 au vert)"
if ($codeMaven -ne 0) { exit 1 }

$jar = Get-ChildItem (Join-Path $Root "target\*.jar") |
       Where-Object { $_.Name -notmatch '^original-|sources|javadoc' } | Select-Object -First 1
Ecrire "JAR : $($jar.Name) ($([math]::Round($jar.Length / 1MB, 1)) Mo)"

Ecrire "`n--- 2. Contenu du JAR ---" "Cyan"
$contenu = & tar -tf $jar.FullName
Verifier (@($contenu | Select-String "org/apache/poi/").Count -gt 0) "Apache POI inclus dans le JAR"
Verifier (@($contenu | Select-String "taskflow/ExportExcel.class").Count -gt 0) "Classe ExportExcel incluse"

# JAR copié SEUL dans un dossier hors du projet : aucune dépendance externe possible
New-Item -ItemType Directory -Force -Path $Isole | Out-Null
$script:JarIsole = Join-Path $Isole "taskflow.jar"
Copy-Item $jar.FullName $script:JarIsole
Ecrire "JAR copié seul dans : $Isole"

# --------------------------------------------------------------------------
Ecrire "`n--- C1. Export nominal (3 tâches, nom par défaut) ---" "Cyan"
$entree = @"
1
Préparer la démo du sprint
Élevée
2026-12-10
1
Réviser l'intra INF1763


1
Corriger le bogue #17
Basse
2026-11-28
3
3
7

0

"@
$r = Lancer-Jar "C1_nominal" $entree
$f = Join-Path $r.Dossier "exports\taches.xlsx"
Verifier ($r.Console -match "Export réussi : exports[\\/]taches\.xlsx \(3 tâche\(s\)\)") "Message « Export réussi : exports\taches.xlsx (3 tâche(s)) »"
Verifier (Test-Path $f) "Dossier exports\ créé et fichier taches.xlsx présent"
Verifier ($r.Console -notmatch "NoClassDefFoundError|Apache POI est introuvable") "Aucune erreur de dépendance (JAR autonome)"
if (Test-Path $f) { Copy-Item $f (Join-Path $Preuves "S8_C1_taches.xlsx") -Force }
$log = Join-Path $r.Dossier "logs\taskflow.log"
$texteLog = if (Test-Path $log) { Get-Content $log -Raw -Encoding UTF8 } else { "" }
Verifier ($texteLog -match "INFO .*[Ee]xport") "Export journalisé au niveau INFO dans logs\taskflow.log (US-E1)"

# --------------------------------------------------------------------------
Ecrire "`n--- C2. Liste vide ---" "Cyan"
$r = Lancer-Jar "C2_liste_vide" "7`n`n0`n"
$f = Join-Path $r.Dossier "exports\taches.xlsx"
Verifier ($r.Console -match "\(0 tâche\(s\)\)") "Message « Export réussi : ... (0 tâche(s)) »"
Verifier (Test-Path $f) "Classeur créé malgré la liste vide"
if (Test-Path $f) { Copy-Item $f (Join-Path $Preuves "S8_C2_liste_vide.xlsx") -Force }

# --------------------------------------------------------------------------
Ecrire "`n--- C3. Chemin invalide ---" "Cyan"
$r = Lancer-Jar "C3_chemin_invalide" "1`nTâche test`n`n`n7`ndossier_inexistant\rapport`n2`n0`n"
Verifier ($r.Console -match "est introuvable") "Message clair « le dossier ... est introuvable »"
Verifier ($r.Console -notmatch "Export réussi") "Aucun message de succès"
Verifier ($r.Console -notmatch "Exception|\tat ") "Aucune trace d'exception dans la console"
Verifier ($r.Console -match "Tâche test" -and $r.Console -match "Au revoir") "Application toujours utilisable (liste affichée, sortie normale)"
Verifier (-not (Test-Path (Join-Path $r.Dossier "dossier_inexistant"))) "Aucun dossier ni fichier créé"
$log = Join-Path $r.Dossier "logs\taskflow.log"
$texteLog = if (Test-Path $log) { Get-Content $log -Raw -Encoding UTF8 } else { "" }
Verifier ($texteLog -match "ERROR") "Échec journalisé au niveau ERROR dans logs\taskflow.log (US-E3)"

# --------------------------------------------------------------------------
Ecrire "`n--- C4. Nom personnalisé (sans .xlsx, avec espaces et accents) ---" "Cyan"
$r = Lancer-Jar "C4_nom_personnalise" "1`nTâche test`n`n`n7`nRapport Équipe10 décembre`n0`n"
$f = Join-Path $r.Dossier "Rapport Équipe10 décembre.xlsx"
Verifier ($r.Console -match "Export réussi : Rapport Équipe10 décembre\.xlsx \(1 tâche\(s\)\)") "Message avec le chemin réellement utilisé (.xlsx ajouté)"
Verifier (Test-Path -LiteralPath $f) "Fichier « Rapport Équipe10 décembre.xlsx » créé"
if (Test-Path -LiteralPath $f) { Copy-Item -LiteralPath $f (Join-Path $Preuves "S8_C4_Rapport Équipe10 décembre.xlsx") -Force }

# --------------------------------------------------------------------------
Ecrire "`n=== Bilan S8 : $echecs échec(s) ===" $(if ($echecs -eq 0) { "Green" } else { "Red" })
Ecrire "Preuves : $Preuves"
exit $echecs
