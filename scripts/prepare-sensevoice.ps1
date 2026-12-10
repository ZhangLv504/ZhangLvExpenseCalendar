# Run from any directory. Artifacts are verified before extraction or use.
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$deps = Join-Path $repo 'android-kotlin/speech-deps'
$cache = Join-Path $repo '.cache'
$modelDir = Join-Path $deps 'assets/sensevoice'
New-Item -ItemType Directory -Force -Path $deps, $cache, $modelDir | Out-Null

function Test-Sha256($Path, $Sha256) {
    (Test-Path -LiteralPath $Path -PathType Leaf) -and
        ((Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash -eq $Sha256)
}

function Get-VerifiedFile($Url, $Destination, $Sha256) {
    if (Test-Sha256 $Destination $Sha256) { return }
    $partial = "$Destination.part"
    & curl.exe --fail --location --retry 2 --output $partial $Url
    if ($LASTEXITCODE -ne 0 -or -not (Test-Sha256 $partial $Sha256)) {
        throw "Download or SHA-256 verification failed for $Url"
    }
    Move-Item -LiteralPath $partial -Destination $Destination -Force
}

$aar = 'sherpa-onnx-static-link-onnxruntime-2.0.3.aar'
Get-VerifiedFile "https://github.com/k2-fsa/sherpa-onnx/releases/download/v2.0.3/$aar" `
    (Join-Path $deps $aar) '7744a3a8f08f017d59c2d8ed8d9b700345561f5abe9f4e06dc6eaef3a0b977b4'

$model = 'sherpa-onnx-sense-voice-zh-en-ja-ko-yue-int8-2024-07-17'
$files = @{
    'model.int8.onnx' = 'c71f0ce00bec95b07744e116345e33d8cbbe08cef896382cf907bf4b51a2cd51'
    'tokens.txt' = 'f449eb28dc567533d7fa59be34e2abca8784f771850c78a47fb731a31429a1dc'
}
if ($files.Keys | Where-Object { -not (Test-Sha256 (Join-Path $modelDir $_) $files[$_]) }) {
    $archive = Join-Path $cache 'sense-voice-int8-2024-07-17.tar.bz2'
    Get-VerifiedFile "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/$model.tar.bz2" `
        $archive '7d1efa2138a65b0b488df37f8b89e3d91a60676e416f515b952358d83dfd347e'
    $entries = @($files.Keys | ForEach-Object { "$model/$_" })
    & tar.exe -xf $archive -C $cache @entries
    if ($LASTEXITCODE -ne 0) { throw "Extraction failed for $archive" }
    foreach ($file in $files.Keys) {
        $extracted = Join-Path $cache "$model/$file"
        if (-not (Test-Sha256 $extracted $files[$file])) { throw "SHA-256 mismatch for $file" }
        Copy-Item -LiteralPath $extracted -Destination (Join-Path $modelDir $file) -Force
    }
}
Write-Output 'Verified sherpa-onnx 2.0.3 and SenseVoiceSmall INT8.'
