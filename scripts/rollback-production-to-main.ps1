param(
    [string]$ArchiveTag = ""
)

$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location $repoRoot

git fetch origin --prune | Out-Null

$productionCommit = (git rev-parse origin/production).Trim()
$mainCommit = (git rev-parse origin/main).Trim()

if (-not $productionCommit -or -not $mainCommit) {
    throw "Failed to resolve origin/production or origin/main."
}

if (-not $ArchiveTag) {
    $timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
    $ArchiveTag = "rollback-source-$timestamp"
}

$existingTag = git tag --list $ArchiveTag
if ($existingTag) {
    throw "Tag '$ArchiveTag' already exists."
}

git tag -a $ArchiveTag $productionCommit -m "Production before rollback $ArchiveTag" | Out-Null
git push origin refs/tags/$ArchiveTag | Out-Null
git push origin "$mainCommit`:refs/heads/production" --force-with-lease="refs/heads/production:$productionCommit" | Out-Null

Write-Host "Rollback completed."
Write-Host "Archived previous production as tag $ArchiveTag"
Write-Host "production -> $mainCommit"
