param(
    [string]$Repository = "jinq60/FIFAWorldCup",
    [string]$GitHubTokenFile = (Join-Path (Resolve-Path (Join-Path $PSScriptRoot "..")) "github.txt"),
    [Parameter(Mandatory = $true)]
    [string]$ProdSshHost,
    [string]$ProdSshPort = "22",
    [Parameter(Mandatory = $true)]
    [string]$ProdSshUser,
    [Parameter(Mandatory = $true)]
    [string]$PrivateKeyPath,
    [Parameter(Mandatory = $true)]
    [string]$GhcrUsername,
    [Parameter(Mandatory = $true)]
    [string]$GhcrToken,
    [string]$KnownHosts = ""
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
    throw "GitHub CLI 'gh' is required for secret setup."
}

if (-not (Test-Path $GitHubTokenFile)) {
    throw "GitHub token file not found: $GitHubTokenFile"
}

if (-not (Test-Path $PrivateKeyPath)) {
    throw "SSH private key file not found: $PrivateKeyPath"
}

$env:GH_TOKEN = (Get-Content $GitHubTokenFile -Raw).Trim()

$privateKey = Get-Content $PrivateKeyPath -Raw

$secrets = @{
    PROD_SSH_HOST = $ProdSshHost
    PROD_SSH_PORT = $ProdSshPort
    PROD_SSH_USER = $ProdSshUser
    PROD_SSH_PRIVATE_KEY = $privateKey
    GHCR_USERNAME = $GhcrUsername
    GHCR_TOKEN = $GhcrToken
}

if ($KnownHosts) {
    $secrets["PROD_SSH_KNOWN_HOSTS"] = $KnownHosts
}

foreach ($secret in $secrets.GetEnumerator()) {
    $secret.Value | gh secret set $secret.Key --repo $Repository
}

Write-Host "Repository secrets updated for $Repository"
