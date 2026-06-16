param(
    [Parameter(Mandatory = $true)]
    [string]$ReleaseTag
)

$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location $repoRoot

git fetch origin --prune | Out-Null

$productionCommit = (git rev-parse origin/production).Trim()
$developCommit = (git rev-parse origin/develop).Trim()

if (-not $productionCommit -or -not $developCommit) {
    throw "Failed to resolve origin/production or origin/develop."
}

$existingTag = git tag --list $ReleaseTag
if ($existingTag) {
    throw "Tag '$ReleaseTag' already exists."
}

git branch -f main $productionCommit | Out-Null
git tag -a $ReleaseTag $developCommit -m "Release $ReleaseTag" | Out-Null
git push origin refs/heads/main:refs/heads/main | Out-Null
git push origin refs/tags/$ReleaseTag | Out-Null
git push origin "$developCommit`:refs/heads/production" --force-with-lease="refs/heads/production:$productionCommit" | Out-Null

Write-Host "Release promoted."
Write-Host "main -> $productionCommit"
Write-Host "production -> $developCommit"
Write-Host "tag -> $ReleaseTag"
