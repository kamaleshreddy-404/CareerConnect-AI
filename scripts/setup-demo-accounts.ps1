<#
.SYNOPSIS
    Configures unique strong BCrypt demo passwords locally for CareerConnect AI.
    Credentials are stored ONLY in the gitignored .env.local file and hashed into MySQL
    via DemoAccountInitializer. Never commit .env.local or real passwords to GitHub.
#>

param(
    [switch]$GenerateRandom
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
$EnvFile = Join-Path $RepoRoot ".env.local"

function New-StrongDemoPassword {
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    $lower = "abcdefghijkmnopqrstuvwxyz"
    $digits = "23456789"
    $special = "@#$%!&*?"
    $all = $upper + $lower + $digits + $special

    $chars = New-Object char[] 14
    $buf = New-Object byte[] 14
    $rng.GetBytes($buf)
    $chars[0] = $upper[$buf[0] % $upper.Length]
    $chars[1] = $lower[$buf[1] % $lower.Length]
    $chars[2] = $digits[$buf[2] % $digits.Length]
    $chars[3] = $special[$buf[3] % $special.Length]
    for ($i = 4; $i -lt 14; $i++) {
        $chars[$i] = $all[$buf[$i] % $all.Length]
    }
    return -join ($chars | Get-Random -Count 14)
}

if ($GenerateRandom) {
    $candPwd = New-StrongDemoPassword
    $recPwd = New-StrongDemoPassword
    $adminPwd = New-StrongDemoPassword
    while ($recPwd -eq $candPwd) { $recPwd = New-StrongDemoPassword }
    while ($adminPwd -eq $candPwd -or $adminPwd -eq $recPwd) { $adminPwd = New-StrongDemoPassword }
} else {
    $candSecure = Read-Host "Enter strong password for Candidate (alex.student@college.edu)" -AsSecureString
    $recSecure = Read-Host "Enter strong password for Recruiter (recruiter@techcorp.com)" -AsSecureString
    $adminSecure = Read-Host "Enter strong password for Admin (admin@careerconnect.ai)" -AsSecureString

    $candPwd = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($candSecure))
    $recPwd = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($recSecure))
    $adminPwd = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($adminSecure))
}

if ($candPwd -eq $recPwd -or $candPwd -eq $adminPwd -or $recPwd -eq $adminPwd) {
    Write-Error "Candidate, Recruiter, and Admin passwords must be completely distinct."
    exit 1
}

@"
# Local CareerConnect AI Demo Credentials (GITIGNORED - DO NOT COMMIT)
CAREERCONNECT_DEMO_CANDIDATE_PASSWORD=$candPwd
CAREERCONNECT_DEMO_RECRUITER_PASSWORD=$recPwd
CAREERCONNECT_DEMO_ADMIN_PASSWORD=$adminPwd
"@ | Set-Content -Path $EnvFile -Encoding UTF8

$env:CAREERCONNECT_DEMO_CANDIDATE_PASSWORD = $candPwd
$env:CAREERCONNECT_DEMO_RECRUITER_PASSWORD = $recPwd
$env:CAREERCONNECT_DEMO_ADMIN_PASSWORD = $adminPwd

Write-Host "[OK] Saved local demo env configuration to .env.local (gitignored)." -ForegroundColor Green
Write-Host "Applying BCrypt hashes to MySQL via DemoAccountInitializer..." -ForegroundColor Cyan

$classesDir = Join-Path $RepoRoot "target\classes"
$libPattern = Join-Path $RepoRoot "target\CareerConnectAI\WEB-INF\lib\*"
$mysqlJar = Get-ChildItem -Path "$env:USERPROFILE\.m2\repository" -Recurse -Filter "mysql-connector-j-*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
$bcryptJar = Get-ChildItem -Path "$env:USERPROFILE\.m2\repository" -Recurse -Filter "jbcrypt-*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
$servletJar = Get-ChildItem -Path "$env:USERPROFILE\.m2\repository" -Recurse -Filter "jakarta.servlet-api-*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName

$cp = "$classesDir;$bcryptJar;$mysqlJar;$servletJar"
$javaExe = "C:\Program Files\Java\jdk-22\bin\java.exe"
if (-not (Test-Path $javaExe)) { $javaExe = "java" }
& $javaExe -cp $cp com.careerconnect.util.DemoAccountInitializer
