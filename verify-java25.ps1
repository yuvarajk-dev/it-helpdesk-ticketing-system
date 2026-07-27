$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot'
& 'C:\Users\Redmibook - Yuvi\.maven\maven-3.10.0-rc-1\bin\mvn.cmd' clean verify '-Djacoco.skip=false' *> 'verify.log'
if ($LASTEXITCODE -eq 0) {
    Write-Output 'VERIFY_OK'
} else {
    Write-Output 'VERIFY_FAILED'
    exit $LASTEXITCODE
}
