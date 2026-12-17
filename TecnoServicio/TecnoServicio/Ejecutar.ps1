param([ValidateSet("App","Pruebas")][string]$Modo="App",[string]$HostName="localhost",[int]$Port=5432,[string]$DbUser="postgres")
$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
Get-Command java -ErrorAction Stop | Out-Null
Get-Command mvn -ErrorAction Stop | Out-Null
$secret = Read-Host "Clave PostgreSQL ($DbUser)" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
$old = @{}; foreach($name in @('DB_URL','DB_USER','DB_PASSWORD','TECNOSERVICIO_IT')) { $old[$name]=[Environment]::GetEnvironmentVariable($name,'Process') }
try {
  $env:DB_URL="jdbc:postgresql://${HostName}:${Port}/bd_mantenimiento"
  $env:DB_USER=$DbUser
  $env:DB_PASSWORD=[Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
  if ($Modo -eq "Pruebas") { $env:TECNOSERVICIO_IT="1"; & mvn clean test }
  else { & mvn javafx:run }
  if ($LASTEXITCODE -ne 0) { throw "Maven termino con error. Revise la salida." }
} finally {
  [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
  foreach($name in $old.Keys) { [Environment]::SetEnvironmentVariable($name,$old[$name],'Process') }
}
