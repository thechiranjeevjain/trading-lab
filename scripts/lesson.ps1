param([Parameter(Mandatory)][string]$Day)
$ErrorActionPreference = 'Stop'
if ($Day -notmatch '^(0[1-9]|[1-3][0-9]|4[0-5])$') {
    throw 'Supply a two digit day from 01 through 45.'
}
Push-Location -LiteralPath (Join-Path $PSScriptRoot '..')
try {
    & .\mvnw.cmd -q -Pexercises "-Dtest=Day$($Day)ExerciseTest" test
    $status = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $status
