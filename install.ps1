$repo = "rishabhrawat05/springforge"
$installDir = "$env:USERPROFILE\.springforge"

Write-Host "Fetching latest SpringForge release..."
$release = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/latest"
$version = $release.tag_name -replace '^v',''

Write-Host "Installing SpringForge CLI v$version..."

$zipUrl = "https://github.com/$repo/releases/download/v$version/springforge-$version.zip"
$zipPath = "$env:TEMP\springforge.zip"

Invoke-WebRequest -Uri $zipUrl -OutFile $zipPath
Remove-Item -Recurse -Force $installDir -ErrorAction SilentlyContinue
Expand-Archive -Path $zipPath -DestinationPath $installDir

$binPath = "$installDir\springforge-$version\bin"
$currentPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($currentPath -notlike "*$binPath*") {
    [Environment]::SetEnvironmentVariable("Path", "$currentPath;$binPath", "User")
    Write-Host "Added to PATH."
}

Write-Host ""
Write-Host "Installed! Restart your terminal, then try:"
Write-Host "  springforge create myproject"