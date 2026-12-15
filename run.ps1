$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!(Get-ChildItem lib/mysql-connector-j*.jar -ErrorAction SilentlyContinue)) { throw 'Put MySQL Connector/J jar in lib (see README).' }
javac -d out (Get-ChildItem src/lostify/*.java).FullName
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp 'out;lib/*' lostify.Main @args
