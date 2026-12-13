# =====================================================================
#  Jahir's Legend - instalador, lanzador y preparador de la entrega
#
#  JUGAR.bat             -> prepara todo y abre el juego
#  PREPARAR-ENTREGA.bat  -> prepara todo y deja la carpeta "entrega" con:
#       JahirsLegend-Windows.zip  (JahirsLegend.exe con Java incluido)
#       JahirsLegend.jar          (para PCs que ya tienen Java)
#
#  Pasos automáticos:
#    1) copia las imágenes del pack DENTRO del proyecto (si faltan)
#    2) usa tu JDK 17+ o descarga uno portátil (JDK 21)
#    3) descarga Maven portátil
#    4) compila y verifica que el .jar trae todas las imágenes
#  Lo descargado queda en ".herramientas". No instala nada en Windows.
#  Todo lo que pasa se guarda en registro-instalacion.txt.
# =====================================================================
param([switch]$Entrega)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

# Algunas PCs tienen mal la variable ComSpec y entonces Windows no encuentra cmd.exe
$cmdReal = Join-Path $env:SystemRoot 'System32\cmd.exe'
if (-not $env:ComSpec -or -not (Test-Path $env:ComSpec)) { $env:ComSpec = $cmdReal }

$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz
$herr = Join-Path $raiz '.herramientas'
New-Item -ItemType Directory -Force -Path $herr | Out-Null
$Host.UI.RawUI.WindowTitle = "Jahir's Legend"
try { Start-Transcript -Path (Join-Path $raiz 'registro-instalacion.txt') -Force | Out-Null } catch { }

function Paso([string]$t) { Write-Host ''; Write-Host ">> $t" -ForegroundColor Yellow }
function Ok([string]$t) { Write-Host "   $t" -ForegroundColor Green }
function Falla([string]$t) {
    Write-Host ''
    Write-Host "PROBLEMA: $t" -ForegroundColor Red
    Write-Host 'Envía una foto de esta ventana o el archivo registro-instalacion.txt.' -ForegroundColor Red
    try { Stop-Transcript | Out-Null } catch { }
    exit 1
}

function Descargar([string]$url, [string]$destino, [string]$que) {
    Write-Host "   Descargando $que ..." -NoNewline
    try {
        Invoke-WebRequest -Uri $url -OutFile $destino -UseBasicParsing
    } catch {
        Write-Host ''
        Falla "No se pudo descargar $que. Revisa la conexión a internet y vuelve a intentarlo.`n$($_.Exception.Message)"
    }
    Write-Host ' listo.' -ForegroundColor Green
}

function Descomprimir([string]$zip, [string]$destino) {
    New-Item -ItemType Directory -Force -Path $destino | Out-Null
    $tar = Get-Command tar.exe -ErrorAction SilentlyContinue
    if ($tar) {
        & $tar.Source -xf $zip -C $destino
        if ($LASTEXITCODE -eq 0) { return }
    }
    Expand-Archive -Path $zip -DestinationPath $destino -Force
}

Write-Host '=====================================================' -ForegroundColor Cyan
Write-Host "           J A H I R ' S   L E G E N D" -ForegroundColor Cyan
Write-Host '=====================================================' -ForegroundColor Cyan
Write-Host "   Carpeta del proyecto: $raiz"

if ($raiz -like "*\AppData\Local\Temp\*" -or $raiz -like "*.zip*") {
    Falla 'Estás abriendo el juego desde DENTRO del ZIP. Clic derecho en el ZIP -> "Extraer todo", y abre el .bat desde la carpeta extraída.'
}

# ---------------------------------------------------------------------
# 1) Imágenes del pack (quedan DENTRO del proyecto y del .jar)
# ---------------------------------------------------------------------
$assets = Join-Path $raiz 'src\main\resources\assets'
$prueba = Join-Path $assets 'Character\Idle\Idle-Sheet.png'

function BuscarPack([string[]]$carpetas, [int]$profundidad) {
    foreach ($c in $carpetas) {
        if (-not $c -or -not (Test-Path $c)) { continue }
        $hit = Get-ChildItem -Path $c -Recurse -Depth $profundidad -Filter 'Idle-Sheet.png' -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -like '*\Character\Idle\Idle-Sheet.png' -and $_.FullName -notlike "$raiz\*" } |
            Select-Object -First 1
        if ($hit) { return $hit.Directory.Parent.Parent.FullName }
    }
    return $null
}

if (-not (Test-Path $prueba)) {
    Paso '1/4  Buscando el pack "Legacy Fantasy - High Forest"...'
    $u = $env:USERPROFILE
    $rapidos = @("$u\Downloads", "$u\Desktop", "$u\OneDrive\Desktop", "$u\OneDrive\Escritorio", "$u\Documents",
                 "$u\OneDrive\Documents", "$u\OneDrive\Documentos", (Split-Path -Parent $raiz))
    $origen = BuscarPack $rapidos 6

    if (-not $origen) {
        $zip = Get-ChildItem -Path "$u\Downloads", "$u\Desktop", "$u\OneDrive\Desktop" -Filter '*.zip' -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -like '*Legacy*' -or $_.Name -like '*High*Forest*' } | Select-Object -First 1
        if ($zip) {
            Write-Host "   Encontré el pack comprimido: $($zip.Name). Descomprimiendo..."
            $tmp = Join-Path $herr 'pack'
            Descomprimir $zip.FullName $tmp
            $origen = BuscarPack @($tmp) 8
        }
    }
    if (-not $origen) {
        Write-Host '   Buscando en toda tu carpeta de usuario (puede tardar un poco)...'
        $origen = BuscarPack @($u) 8
    }
    if (-not $origen) {
        Write-Host '   No lo encontré solo. Se abrirá una ventana: elige la carpeta del pack.' -ForegroundColor Yellow
        Add-Type -AssemblyName System.Windows.Forms
        $dueno = New-Object System.Windows.Forms.Form -Property @{ TopMost = $true; ShowInTaskbar = $false }
        $dlg = New-Object System.Windows.Forms.FolderBrowserDialog
        $dlg.Description = 'Elige la carpeta del pack Legacy Fantasy (la que contiene Character, Mob, Trees...)'
        if ($dlg.ShowDialog($dueno) -eq 'OK') { $origen = BuscarPack @($dlg.SelectedPath) 8 }
        $dueno.Dispose()
    }
    if (-not $origen) { Falla 'No encontré las imágenes del pack. Descomprime el pack (por ejemplo en Descargas) y vuelve a abrir el .bat.' }

    Ok "Pack encontrado en: $origen"
    $n = 0
    Get-ChildItem -Path $origen -Recurse -Filter '*.png' | ForEach-Object {
        $rel = $_.FullName.Substring($origen.Length).TrimStart('\')
        $dest = Join-Path $assets $rel
        New-Item -ItemType Directory -Force -Path (Split-Path -Parent $dest) | Out-Null
        Copy-Item -LiteralPath $_.FullName -Destination $dest -Force
        $n++
    }
    Ok "$n imágenes copiadas dentro del proyecto (src\main\resources\assets)."
} else {
    $n = (Get-ChildItem -Path $assets -Recurse -Filter '*.png').Count
    Paso "1/4  Imágenes del pack: ya están dentro del proyecto ($n archivos)."
}

# ---------------------------------------------------------------------
# 2) JDK 17 o superior
# ---------------------------------------------------------------------
Paso '2/4  Revisando Java...'
function VersionJava([string]$exe) {
    if (-not $exe -or -not (Test-Path $exe)) { return 0 }
    $antes = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $salida = (& $exe -version 2>&1 | ForEach-Object { "$_" }) -join "`n"
    $ErrorActionPreference = $antes
    if ($salida -match 'version "(\d+)(?:\.(\d+))?') {
        $m = [int]$Matches[1]
        if ($m -eq 1 -and $Matches[2]) { $m = [int]$Matches[2] }
        return $m
    }
    return 0
}

$candidatos = @()
$candidatos += Get-ChildItem -Path (Join-Path $herr 'jdk') -Recurse -Depth 3 -Filter 'java.exe' -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }
if ($env:JAVA_HOME) { $candidatos += (Join-Path $env:JAVA_HOME 'bin\java.exe') }
$enPath = Get-Command java.exe -ErrorAction SilentlyContinue
if ($enPath) { $candidatos += $enPath.Source }

$java = $null
foreach ($c in $candidatos) {
    $bin = Split-Path -Parent $c
    # se necesita un JDK completo (javac para compilar y jpackage para el .exe)
    if ((Test-Path (Join-Path $bin 'javac.exe')) -and (Test-Path (Join-Path $bin 'jpackage.exe')) -and (VersionJava $c) -ge 17) {
        $java = $c; break
    }
}
if (-not $java) {
    Write-Host '   No hay un JDK 17+ en esta PC. Descargo uno portátil (solo la primera vez, ~190 MB).'
    $arq = if ($env:PROCESSOR_ARCHITECTURE -eq 'ARM64') { 'aarch64' } else { 'x64' }
    $zipJdk = Join-Path $herr 'jdk.zip'
    Descargar "https://api.adoptium.net/v3/binary/latest/21/ga/windows/$arq/jdk/hotspot/normal/eclipse?project=jdk" $zipJdk 'Java 21 (Eclipse Temurin)'
    Write-Host '   Descomprimiendo Java...'
    Descomprimir $zipJdk (Join-Path $herr 'jdk')
    Remove-Item $zipJdk -Force
    $java = Get-ChildItem -Path (Join-Path $herr 'jdk') -Recurse -Depth 3 -Filter 'java.exe' | Select-Object -First 1 -ExpandProperty FullName
    if (-not $java) { Falla 'No se pudo preparar Java.' }
}
$env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $java)
$env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path
Ok "Java $(VersionJava $java) listo ($env:JAVA_HOME)."

# ---------------------------------------------------------------------
# 3) Maven portátil
# ---------------------------------------------------------------------
Paso '3/4  Revisando Maven...'
$verMaven = '3.9.9'
$mvn = Join-Path $herr "apache-maven-$verMaven\bin\mvn.cmd"
if (-not (Test-Path $mvn)) {
    $zipMvn = Join-Path $herr 'maven.zip'
    Descargar "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$verMaven/apache-maven-$verMaven-bin.zip" $zipMvn 'Maven'
    Descomprimir $zipMvn $herr
    Remove-Item $zipMvn -Force
    if (-not (Test-Path $mvn)) { Falla 'No se pudo preparar Maven.' }
}
Ok 'Maven listo.'

# ---------------------------------------------------------------------
# 4) Compilar (si el código o las imágenes cambiaron) y verificar
# ---------------------------------------------------------------------
$jar = Join-Path $raiz 'target\JahirsLegend.jar'
$necesita = $Entrega -or -not (Test-Path $jar)
if (-not $necesita) {
    $fechaJar = (Get-Item $jar).LastWriteTime
    $cambios = Get-ChildItem -Path (Join-Path $raiz 'src'), (Join-Path $raiz 'pom.xml') -Recurse -File |
        Where-Object { $_.LastWriteTime -gt $fechaJar } | Select-Object -First 1
    $necesita = [bool]$cambios
}
if ($necesita) {
    Paso '4/4  Compilando el juego (la primera vez descarga JavaFX y tarda 1-3 minutos)...'
    $ErrorActionPreference = 'Continue'
    # Maven se arranca directamente con java (sin mvn.cmd), así no depende de cmd.exe
    $mavenHome = Split-Path -Parent (Split-Path -Parent $mvn)
    $classworlds = Get-ChildItem -Path (Join-Path $mavenHome 'boot') -Filter 'plexus-classworlds-*.jar' | Select-Object -First 1 -ExpandProperty FullName
    & $java "-Dclassworlds.conf=$(Join-Path $mavenHome 'bin\m2.conf')" "-Dmaven.home=$mavenHome" `
        "-Dmaven.multiModuleProjectDirectory=$raiz" -classpath $classworlds `
        org.codehaus.plexus.classworlds.launcher.Launcher -B -ntp clean package 2>&1 | ForEach-Object { Write-Host "   $_" }
    $codigo = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    if ($codigo -ne 0 -or -not (Test-Path $jar)) { Falla 'La compilación falló (mira los mensajes de arriba).' }
} else {
    Paso '4/4  El juego ya está compilado.'
}

# Verificación: el .jar debe traer las imágenes adentro
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archivoJar = [System.IO.Compression.ZipFile]::OpenRead($jar)
$imagenesEnJar = @($archivoJar.Entries | Where-Object { $_.FullName -like 'assets/*.png' }).Count
$tieneHeroe = [bool]($archivoJar.Entries | Where-Object { $_.FullName -eq 'assets/Character/Idle/Idle-Sheet.png' })
$archivoJar.Dispose()
if (-not $tieneHeroe -or $imagenesEnJar -lt 20) {
    Falla "El .jar no trae las imágenes ($imagenesEnJar encontradas). Borra la carpeta target y vuelve a intentarlo."
}
Ok "Verificado: JahirsLegend.jar trae $imagenesEnJar imágenes adentro."

# ---------------------------------------------------------------------
# Preparar la entrega
# ---------------------------------------------------------------------
if ($Entrega) {
    Paso 'Creando el ejecutable de Windows (JahirsLegend.exe con Java incluido)...'
    $jpackage = Join-Path $env:JAVA_HOME 'bin\jpackage.exe'
    $dist = Join-Path $raiz 'dist'
    if (Test-Path $dist) { Remove-Item $dist -Recurse -Force }
    $entrada = Join-Path $dist 'entrada'
    New-Item -ItemType Directory -Force -Path $entrada | Out-Null
    Copy-Item $jar $entrada
    $ErrorActionPreference = 'Continue'
    & $jpackage --type app-image --name JahirsLegend --input $entrada --main-jar JahirsLegend.jar `
        --main-class jahirslegend.Launcher --dest $dist --app-version 1.0 --vendor "Jahir's Legend" 2>&1 |
        ForEach-Object { Write-Host "   $_" }
    $codigo = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    $app = Join-Path $dist 'JahirsLegend'
    if ($codigo -ne 0 -or -not (Test-Path (Join-Path $app 'JahirsLegend.exe'))) { Falla 'No se pudo crear el ejecutable.' }
    Remove-Item $entrada -Recurse -Force

    $salida = Join-Path $raiz 'entrega'
    if (Test-Path $salida) { Remove-Item $salida -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $salida | Out-Null
    Write-Host '   Comprimiendo...'
    Compress-Archive -Path $app -DestinationPath (Join-Path $salida 'JahirsLegend-Windows.zip')
    Copy-Item $jar (Join-Path $salida 'JahirsLegend.jar')
    Remove-Item $dist -Recurse -Force

    Write-Host ''
    Write-Host '=====================================================' -ForegroundColor Green
    Write-Host '  ENTREGA LISTA en la carpeta "entrega":' -ForegroundColor Green
    Write-Host '   - JahirsLegend-Windows.zip  -> se descomprime y se abre JahirsLegend.exe' -ForegroundColor Green
    Write-Host '                                  (no necesita Java ni nada instalado)' -ForegroundColor Green
    Write-Host '   - JahirsLegend.jar          -> para PCs que ya tienen Java 17+' -ForegroundColor Green
    Write-Host '  Las imágenes ya están dentro del proyecto: súbelo a GitHub tal cual.' -ForegroundColor Green
    Write-Host '=====================================================' -ForegroundColor Green
    Start-Process explorer.exe $salida
    try { Stop-Transcript | Out-Null } catch { }
    Read-Host 'Presiona ENTER para cerrar'
    exit 0
}

# ---------------------------------------------------------------------
# Jugar
# ---------------------------------------------------------------------
try { Stop-Transcript | Out-Null } catch { }
Write-Host ''
Write-Host '¡Abriendo Jahir''s Legend! (no cierres esta ventana mientras juegas)' -ForegroundColor Cyan
$registro = Join-Path $raiz 'registro.txt'
$ErrorActionPreference = 'Continue'
& $java -jar $jar 2>&1 | ForEach-Object { "$_" } | Tee-Object -FilePath $registro | ForEach-Object { Write-Host "   $_" -ForegroundColor DarkGray }
exit 0
