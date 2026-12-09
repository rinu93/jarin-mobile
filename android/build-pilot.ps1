param(
    [Parameter(Mandatory=$true)][string]$Jdk,
    [Parameter(Mandatory=$true)][string]$BuildTools,
    [Parameter(Mandatory=$true)][string]$PlatformJar,
    [Parameter(Mandatory=$true)][string]$BuildDirectory,
    [Parameter(Mandatory=$true)][string]$OutputApk,
    [string]$AndroidProject = $PSScriptRoot
)
$ErrorActionPreference = 'Stop'

function Invoke-Tool([string]$Program, [string[]]$ToolArgs) {
    & $Program @ToolArgs
    if ($LASTEXITCODE -ne 0) { throw "$(Split-Path -Leaf $Program) failed with exit code $LASTEXITCODE." }
}

$java = Join-Path $Jdk 'bin/java.exe'
$javac = Join-Path $Jdk 'bin/javac.exe'
$keytool = Join-Path $Jdk 'bin/keytool.exe'
$aapt = Join-Path $BuildTools 'aapt2.exe'
$align = Join-Path $BuildTools 'zipalign.exe'
$d8 = Join-Path $BuildTools 'lib/d8.jar'
$signer = Join-Path $BuildTools 'lib/apksigner.jar'
$source = Join-Path $AndroidProject 'app/src/main'
$phoneLayout = Join-Path (Split-Path -Parent $AndroidProject) 'phone-layout'
$dirs = @($BuildDirectory, (Join-Path $BuildDirectory 'java'), (Join-Path $BuildDirectory 'classes'), (Join-Path $BuildDirectory 'dex'))
foreach ($dir in $dirs) { $null = New-Item -ItemType Directory -Force -Path $dir }
$generated = $dirs[1]
$classes = $dirs[2]
$dex = $dirs[3]
$manifest = Join-Path $BuildDirectory 'AndroidManifest.xml'
$resources = Join-Path $BuildDirectory 'resources.zip'
$unsigned = Join-Path $BuildDirectory 'unsigned.apk'
$aligned = Join-Path $BuildDirectory 'aligned.apk'
$key = Join-Path $BuildDirectory 'jarin-pilot.jks'
$content = (Get-Content -LiteralPath (Join-Path $source 'AndroidManifest.xml') -Raw).Replace(
    '<manifest xmlns:android=', '<manifest package="com.jarinfitness.studio.preview" xmlns:android=')
[IO.File]::WriteAllText($manifest, $content, (New-Object Text.UTF8Encoding($false)))

Invoke-Tool $aapt @('compile','--dir',(Join-Path $source 'res'),'-o',$resources)
Invoke-Tool $aapt @('link','-I',$PlatformJar,'--manifest',$manifest,'--min-sdk-version','26',
    '--target-sdk-version','35','--version-code','3','--version-name','0.3.0','-A',$phoneLayout,
    '--custom-package','com.jarinfitness.studio','--java',$generated,'-o',$unsigned,$resources)
$javaFiles = @((Get-ChildItem -LiteralPath (Join-Path $source 'java') -Recurse -Filter '*.java').FullName)
$javaFiles += @((Get-ChildItem -LiteralPath $generated -Recurse -Filter '*.java').FullName)
Invoke-Tool $javac (@('--release','17','-encoding','UTF-8','-classpath',$PlatformJar,'-d',$classes) + $javaFiles)
$classFiles = @((Get-ChildItem -LiteralPath $classes -Recurse -Filter '*.class').FullName)
Invoke-Tool $java (@('-cp',$d8,'com.android.tools.r8.D8','--lib',$PlatformJar,
    '--min-api','26','--output',$dex) + $classFiles)

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::Open($unsigned, [IO.Compression.ZipArchiveMode]::Update)
try {
    $null = [IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
        $zip, (Join-Path $dex 'classes.dex'), 'classes.dex', [IO.Compression.CompressionLevel]::Optimal)
} finally {
    $zip.Dispose()
}
Invoke-Tool $align @('-f','4',$unsigned,$aligned)
if (!(Test-Path -LiteralPath $key)) {
    Invoke-Tool $keytool @('-genkeypair','-keystore',$key,'-storetype','JKS',
        '-storepass','android','-keypass','android','-alias','jarin-pilot',
        '-keyalg','RSA','-keysize','2048','-validity','3650','-dname','CN=JARIN Android Pilot')
}
Invoke-Tool $java @('-jar',$signer,'sign','--ks',$key,'--ks-key-alias','jarin-pilot',
    '--ks-pass','pass:android','--key-pass','pass:android','--v4-signing-enabled','false','--out',$OutputApk,$aligned)
Invoke-Tool $java @('-jar',$signer,'verify','--verbose','--print-certs',$OutputApk)
Invoke-Tool $align @('-c','4',$OutputApk)
Invoke-Tool $aapt @('dump','badging',$OutputApk)

