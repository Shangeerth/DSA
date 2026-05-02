# Doctor Channeling System - Build and Run Script

$projectRoot = "C:\Users\shang\Downloads\DoctorChannelingSystem\DoctorChannelingSystem"
$outDir = Join-Path $projectRoot "out"
$srcDir = Join-Path $projectRoot "src\main\java"

# Set location
Set-Location $projectRoot
Write-Host "Working directory: $(Get-Location)" -ForegroundColor Cyan

# Clean old output
if (Test-Path $outDir) {
    Write-Host "Cleaning output directory..." -ForegroundColor Yellow
    Remove-Item -Path $outDir -Recurse -Force
}

# Create output directory
New-Item -ItemType Directory -Path $outDir | Out-Null
Write-Host "Output directory ready" -ForegroundColor Green

# Get all Java files
$javaFiles = Get-ChildItem -Path $srcDir -Filter "*.java" -Recurse
Write-Host "Found $($javaFiles.Count) Java files" -ForegroundColor Cyan

# Compile
Write-Host "Compiling..." -ForegroundColor Cyan
$compileArgs = @("-encoding", "UTF-8", "-d", $outDir) + ($javaFiles.FullName)
& javac $compileArgs

if ($LASTEXITCODE -eq 0) {
    $classCount = (Get-ChildItem -Path $outDir -Filter "*.class" -Recurse).Count
    Write-Host "Compilation successful! Generated $classCount class files" -ForegroundColor Green
} else {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}

# Run
Write-Host "`nStarting application...`n" -ForegroundColor Green
& java -cp $outDir xyz.hnd.dsa.app.Main
