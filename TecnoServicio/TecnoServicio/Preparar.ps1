param([string]$PgBin = "C:\Program Files\PostgreSQL\18\bin", [string]$HostName="localhost", [int]$Port=5432, [string]$DbUser="postgres")
$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
$psql = Join-Path $PgBin "psql.exe"
if (-not (Test-Path -LiteralPath $psql)) { $psql = (Get-Command psql -ErrorAction Stop).Source }
$secret = Read-Host "Clave PostgreSQL ($DbUser)" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
$old = $env:PGPASSWORD
$oldEncoding = $env:PGCLIENTENCODING
try {
  $env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
  $env:PGCLIENTENCODING = "UTF8"
  & $psql -X -w -v ON_ERROR_STOP=1 -h $HostName -p $Port -U $DbUser -d postgres -f "sql/00_crear_base.sql"
  if ($LASTEXITCODE -ne 0) { throw "No se pudo preparar la base." }
  $existing = & $psql -X -w -At -v ON_ERROR_STOP=1 -h $HostName -p $Port -U $DbUser -d bd_mantenimiento -c "SELECT count(*) FROM pg_namespace WHERE nspname='mantenimiento';"
  if ($LASTEXITCODE -ne 0) { throw "No se pudo comprobar el esquema." }
  if ([string]$existing -ne "0") { throw "El esquema mantenimiento ya existe. No se modifica. Usa sql/03_verificar.sql para comprobarlo." }
  # Esquema y datos en una sola transaccion: retirar sus BEGIN/COMMIT externos.
  $ddl = [IO.File]::ReadAllText((Join-Path $PSScriptRoot 'sql/01_esquema.sql')) -replace '(?m)^BEGIN;\s*$|^COMMIT;\s*$', ''
  $data = [IO.File]::ReadAllText((Join-Path $PSScriptRoot 'sql/02_datos_prueba.sql')) -replace '(?m)^BEGIN;\s*$|^COMMIT;\s*$', ''
  $temp = [IO.Path]::GetTempFileName()
  try {
    [IO.File]::WriteAllText($temp, "BEGIN;`n$ddl`n$data`nCOMMIT;", (New-Object System.Text.UTF8Encoding($false)))
    & $psql -X -w -v ON_ERROR_STOP=1 -h $HostName -p $Port -U $DbUser -d bd_mantenimiento -f $temp
    if ($LASTEXITCODE -ne 0) { throw "Carga fallida. Transaccion revertida." }
  } finally { Remove-Item -LiteralPath $temp -ErrorAction SilentlyContinue }
  & $psql -X -w -v ON_ERROR_STOP=1 -h $HostName -p $Port -U $DbUser -d bd_mantenimiento -f "sql/03_verificar.sql"
  if ($LASTEXITCODE -ne 0) { throw "Verificacion fallida." }
} finally {
  [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
  $env:PGPASSWORD = $old
  $env:PGCLIENTENCODING = $oldEncoding
}
