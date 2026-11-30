param([string]$TomcatHome='C:\xampp\tomcat',[string]$JdkPath='')
$ErrorActionPreference='Stop'
function Get-JdkMajor([string]$Folder) {
 if([string]::IsNullOrWhiteSpace($Folder)){return $null}
 $Folder=$Folder.Trim().Trim('"')
 if(!(Test-Path (Join-Path $Folder 'bin\java.exe')) -or !(Test-Path (Join-Path $Folder 'bin\javac.exe'))){return $null}
 $release=Join-Path $Folder 'release'
 if(!(Test-Path $release)){return $null}
 $match=[regex]::Match((Get-Content $release -Raw),'JAVA_VERSION="(\d+)')
 if(!$match.Success){return $null}
 return [int]$match.Groups[1].Value
}
try {
 if(!(Test-Path (Join-Path $TomcatHome 'bin\catalina.bat'))){throw "No se encontro Tomcat en $TomcatHome. Comprueba la ruta de XAMPP."}
 if(!$JdkPath){
  $candidates=New-Object System.Collections.Generic.List[string]
  foreach($envPath in @($env:JAVA_HOME,$env:JDK_HOME,$env:JRE_HOME)){if($envPath){$candidates.Add($envPath)}}
  $javaCommand=Get-Command java.exe -ErrorAction SilentlyContinue
  if($javaCommand){$candidates.Add((Split-Path (Split-Path $javaCommand.Source -Parent) -Parent))}
  foreach($folder in @((Join-Path $env:USERPROFILE '.jdks'),(Join-Path $env:ProgramFiles 'Java'),(Join-Path $env:ProgramFiles 'Eclipse Adoptium'),(Join-Path $env:ProgramFiles 'Microsoft'),(Join-Path $env:ProgramFiles 'Amazon Corretto'))){
   if(Test-Path $folder){Get-ChildItem $folder -Directory -ErrorAction SilentlyContinue | ForEach-Object {$candidates.Add($_.FullName)}}
  }
  $valid=@($candidates | Select-Object -Unique | Where-Object {(Get-JdkMajor $_) -eq 17})
  if($valid.Count -gt 0){$JdkPath=$valid[0]}else{
   Write-Host 'No se detecto JDK 17. En IntelliJ abre File > Project Structure > SDKs y copia JDK home path.'
   $JdkPath=Read-Host 'Pega la carpeta del JDK 17 (sin agregar \bin)'
  }
 }
 $JdkPath=$JdkPath.Trim().Trim('"')
 if((Get-JdkMajor $JdkPath) -ne 17){throw 'La ruta debe corresponder a un JDK 17 con java.exe y javac.exe. Selecciona o descarga JDK 17 en IntelliJ.'}
 if($JdkPath -match '[\r\n%!]'){throw 'La ruta del JDK contiene caracteres que este asistente no admite. Configura setenv.bat manualmente con la guia.'}
 $destination=Join-Path $TomcatHome 'bin\setenv.bat'
 $existing=''
 if(Test-Path $destination){
  $existing=Get-Content $destination -Raw
  $backup=$destination+'.mype-backup-'+(Get-Date -Format 'yyyyMMdd-HHmmss')
  Copy-Item $destination $backup
  Write-Host "Copia del archivo anterior: $backup"
 }
 $existing=[regex]::Replace($existing,'(?s)\r?\n?rem BEGIN MYPE JAVA.*?rem END MYPE JAVA\r?\n?','')
 $block="`r`nrem BEGIN MYPE JAVA`r`nset `"JAVA_HOME=$JdkPath`"`r`nset `"JRE_HOME=`"`r`nrem END MYPE JAVA`r`n"
 [System.IO.File]::WriteAllText($destination,$existing+$block,[System.Text.Encoding]::Default)
 Write-Host "Tomcat configurado con JDK 17: $JdkPath"
 Write-Host 'Ahora puedes iniciar Tomcat desde XAMPP. Si falla, revisa los logs de Tomcat.'
 & (Join-Path $JdkPath 'bin\java.exe') -version
} catch {
 Write-Host ('ERROR: '+$_.Exception.Message) -ForegroundColor Red
 exit 1
}
