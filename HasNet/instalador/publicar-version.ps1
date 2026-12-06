param(
    [string]$Version = "",
    [string]$Notas = "",
    [string]$Repositorio = "gestion-hasnet/HasNet-Actualizaciones",
    [switch]$SoloPaquete,
    [switch]$SinCompilar
)

$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem

$instalador = $PSScriptRoot
$proyecto = Split-Path $instalador -Parent
$archivoVersion = Join-Path $proyecto "src\Actualizacion\version.properties"
$llave = Join-Path $instalador "firma-actualizaciones.key"
$tokenGuardado = Join-Path $env:APPDATA "HasNet\github-token.dat"
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Paso($texto) { Write-Host ""; Write-Host "== $texto" -ForegroundColor Cyan }

function Comparar-Version($a, $b) {
    $pa = $a.Split('.') | ForEach-Object { [long]$_ }
    $pb = $b.Split('.') | ForEach-Object { [long]$_ }
    for ($i = 0; $i -lt [Math]::Max($pa.Count, $pb.Count); $i++) {
        $x = if ($i -lt $pa.Count) { $pa[$i] } else { 0 }
        $y = if ($i -lt $pb.Count) { $pb[$i] } else { 0 }
        if ($x -ne $y) { if ($x -lt $y) { return -1 } else { return 1 } }
    }
    return 0
}

function Version-Publicada {
    try {
        $respuesta = Invoke-WebRequest -UseBasicParsing -Uri "https://github.com/$Repositorio/releases/latest/download/actualizacion.properties" -TimeoutSec 20
        $texto = if ($respuesta.Content -is [byte[]]) { [Text.Encoding]::UTF8.GetString($respuesta.Content) } else { [string]$respuesta.Content }
        $linea = ($texto -split "`n") | Where-Object { $_ -like "version=*" } | Select-Object -First 1
        if ($linea) { return $linea.Substring(8).Trim() }
    } catch {
        return $null
    }
    return $null
}

function Obtener-Token {
    if ($env:HASNET_GITHUB_TOKEN) { return $env:HASNET_GITHUB_TOKEN }
    if (Test-Path $tokenGuardado) {
        $seguro = Get-Content $tokenGuardado | ConvertTo-SecureString
        return [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($seguro))
    }
    Write-Host "Se necesita un token de GitHub con permiso 'Contents: Read and write' sobre $Repositorio." -ForegroundColor Yellow
    $seguro = Read-Host "Token de GitHub" -AsSecureString
    New-Item -ItemType Directory -Force (Split-Path $tokenGuardado) | Out-Null
    $seguro | ConvertFrom-SecureString | Set-Content $tokenGuardado
    Write-Host "Token guardado cifrado para este usuario de Windows en $tokenGuardado"
    return [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($seguro))
}

if (-not (Test-Path $llave)) { throw "No se encontró la llave de firma $llave. Sin ella los clientes rechazan la actualización." }

Paso "Consultando la última versión publicada"
$publicada = Version-Publicada
if ($publicada) { Write-Host "Última versión publicada: $publicada" } else { Write-Host "No hay versiones publicadas todavía" }

if (-not $Version) {
    $Version = Get-Date -Format "yyyy.MM.dd"
    $consecutivo = 2
    while ($publicada -and (Comparar-Version $Version $publicada) -le 0) {
        $Version = (Get-Date -Format "yyyy.MM.dd") + ".$consecutivo"
        $consecutivo++
    }
    $respuesta = Read-Host "Versión a publicar [$Version]"
    if ($respuesta) { $Version = $respuesta.Trim() }
}
if ($Version -notmatch '^\d{1,9}(\.\d{1,9}){0,4}$') { throw "Versión inválida: $Version (use números separados por punto, ej. 2026.12.05 o 2026.12.05.2)" }
if ($publicada -and (Comparar-Version $Version $publicada) -le 0) { throw "La versión $Version debe ser mayor que la publicada ($publicada)" }
if (-not $SoloPaquete -and -not $Notas) { $Notas = Read-Host "Notas de la versión (qué cambió)" }

Paso "Marcando la versión $Version"
[IO.File]::WriteAllText($archivoVersion, "version=$Version`r`n", $utf8)

if (-not $SinCompilar) {
    Paso "Compilando HasNet"
    $ant = (Get-Command ant -ErrorAction SilentlyContinue).Source
    if (-not $ant) { $ant = "C:\Program Files\NetBeans-12.6\netbeans\extide\ant\bin\ant.bat" }
    & $ant -q -f (Join-Path $proyecto "build.xml") clean jar
    if ($LASTEXITCODE -ne 0) { throw "Falló la compilación de HasNet" }
}

$dist = Join-Path $proyecto "dist"
$contenidoJar = [IO.Compression.ZipFile]::OpenRead((Join-Path $dist "HasNet.jar"))
try {
    $entrada = $contenidoJar.GetEntry("Actualizacion/version.properties")
    $lector = New-Object IO.StreamReader($entrada.Open())
    $versionJar = $lector.ReadToEnd().Trim(); $lector.Close()
} finally { $contenidoJar.Dispose() }
if ($versionJar -ne "version=$Version") { throw "dist\HasNet.jar no tiene la versión $Version ($versionJar). Compile de nuevo sin -SinCompilar." }

Paso "Armando el paquete"
$carpeta = Join-Path $instalador "publicaciones\$Version"
New-Item -ItemType Directory -Force $carpeta | Out-Null
$paquete = Join-Path $carpeta "HasNet-$Version.zip"
if (Test-Path $paquete) { Remove-Item $paquete -Force }
$zip = [IO.Compression.ZipFile]::Open($paquete, [IO.Compression.ZipArchiveMode]::Create)
try {
    [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, (Join-Path $dist "HasNet.jar"), "HasNet.jar", [IO.Compression.CompressionLevel]::Optimal) | Out-Null
    $lib = Join-Path $dist "lib"
    Get-ChildItem $lib -Recurse -File | ForEach-Object {
        $relativa = "lib/" + $_.FullName.Substring($lib.Length + 1).Replace('\', '/')
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, $relativa, [IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally { $zip.Dispose() }
Write-Host ("Paquete: {0} ({1:N1} MB)" -f $paquete, ((Get-Item $paquete).Length / 1MB))

Paso "Firmando"
& java -cp (Join-Path $proyecto "build\classes") Publicacion.HerramientaPublicacion manifiesto $llave $Version $paquete
if ($LASTEXITCODE -ne 0) { throw "No se pudo firmar el paquete" }
$manifiesto = Join-Path $carpeta "actualizacion.properties"

if ($SoloPaquete) {
    Write-Host ""
    Write-Host "Paquete listo en $carpeta (no se publicó)." -ForegroundColor Green
    exit 0
}

Paso "Publicando en GitHub ($Repositorio)"
$token = Obtener-Token
$encabezados = @{ Authorization = "Bearer $token"; Accept = "application/vnd.github+json"; "X-GitHub-Api-Version" = "2022-11-28" }
$cuerpo = @{ tag_name = "v$Version"; name = "HasNet $Version"; body = $Notas; draft = $true } | ConvertTo-Json
$release = Invoke-RestMethod -Method Post -Uri "https://api.github.com/repos/$Repositorio/releases" -Headers $encabezados -Body ([Text.Encoding]::UTF8.GetBytes($cuerpo)) -ContentType "application/json; charset=utf-8"
try {
    foreach ($archivo in @(@{ Ruta = $paquete; Tipo = "application/zip" }, @{ Ruta = $manifiesto; Tipo = "text/plain" })) {
        $nombre = Split-Path $archivo.Ruta -Leaf
        Write-Host "Subiendo $nombre..."
        Invoke-RestMethod -Method Post -Uri "https://uploads.github.com/repos/$Repositorio/releases/$($release.id)/assets?name=$nombre" -Headers $encabezados -ContentType $archivo.Tipo -InFile $archivo.Ruta -TimeoutSec 1800 | Out-Null
    }
    $liberar = @{ draft = $false; make_latest = "true" } | ConvertTo-Json
    Invoke-RestMethod -Method Patch -Uri "https://api.github.com/repos/$Repositorio/releases/$($release.id)" -Headers $encabezados -Body $liberar -ContentType "application/json" | Out-Null
} catch {
    Write-Host "Falló la publicación; se borra el borrador para no dejarlo a medias." -ForegroundColor Red
    Invoke-RestMethod -Method Delete -Uri "https://api.github.com/repos/$Repositorio/releases/$($release.id)" -Headers $encabezados | Out-Null
    throw
}

$verificada = Version-Publicada
if ($verificada -ne $Version) { throw "GitHub todavía no muestra la versión $Version como la última (muestra '$verificada'). Revise la página de releases." }
Write-Host ""
Write-Host "Versión $Version publicada. Los clientes la instalarán la próxima vez que abran HasNet." -ForegroundColor Green
Write-Host "Recuerde hacer commit de src\Actualizacion\version.properties."
