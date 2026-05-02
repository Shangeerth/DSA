# Set project root
$projectRoot = "C:\Users\shang\Downloads\DoctorChannelingSystem\DoctorChannelingSystem"
$outDir = Join-Path $projectRoot "out"
$srcDir = Join-Path $projectRoot "src\main\java"

# Navigate to project
Push-Location $projectRoot
Write-Host "📂 Working directory: $(Get-Location)" -ForegroundColor Cyan

# Create output directory if it doesn't exist
if (-not (Test-Path $outDir)) {
    New-Item -ItemType Directory -Path $outDir | Out-Null
    Write-Host "✓ Created 'out' directory" -ForegroundColor Green
} else {
    Write-Host "✓ 'out' directory exists" -ForegroundColor Green
}

# Clean old compiled files
Write-Host "🧹 Cleaning old compiled files..." -ForegroundColor Yellow
Remove-Item -Path "$outDir\*" -Recurse -Force -ErrorAction SilentlyContinue

# Compile all Java files recursively
Write-Host "`n📦 Compiling Java files..." -ForegroundColor Cyan
$javaFiles = Get-ChildItem -Path $srcDir -Filter "*.java" -Recurse

if ($javaFiles.Count -eq 0) {
    Write-Host "✗ No Java files found in $srcDir" -ForegroundColor Red
    Pop-Location
    exit 1
}

Write-Host "Found $($javaFiles.Count) Java files to compile" -ForegroundColor Gray

# Use full path for javac
javac -encoding UTF-8 -d $outDir $(Get-ChildItem -Path $srcDir -Filter "*.java" -Recurse | ForEach-Object { $_.FullName })

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Compilation successful!" -ForegroundColor Green
    $classFiles = (Get-ChildItem -Path $outDir -Filter "*.class" -Recurse).Count
    Write-Host "✓ Generated $classFiles class files" -ForegroundColor Green
} else {
    Write-Host "✗ Compilation failed with exit code $LASTEXITCODE" -ForegroundColor Red
    Pop-Location
    exit 1
}

# Run the application
Write-Host "`n`n🚀 Starting application..." -ForegroundColor Cyan
Write-Host "Classpath: $outDir" -ForegroundColor Gray
java -cp $outDir xyz.hnd.dsa.app.Main

# Pop back to original directory
Pop-Location