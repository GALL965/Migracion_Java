#pa k se corra en linux

sudo service postgresql start
sudo -u postgres createdb -E UTF8 tiendasw
sudo -u postgres psql -d tiendasw -f Proyecto/script/creacion.sql
sudo -u postgres psql -d tiendasw -f Proyecto/script/llenado.sql

export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export AS_JAVA="$JAVA_HOME"
export PATH="$JAVA_HOME/bin:$HOME/glassfish7/bin:$PATH"

mvn -f Proyecto/proyectoUII/pom.xml clean verify

export TIENDASW_JDBC_URL='jdbc:postgresql://localhost:5432/tiendasw'
export TIENDASW_JDBC_USER='usrtiendasw'
export TIENDASW_JDBC_PASSWORD='usrtiendasw'
export TIENDASW_IMAGES_DIR="$HOME/tiendasw-images"
mkdir -p "$TIENDASW_IMAGES_DIR"

asadmin start-domain domain1
asadmin deploy Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war


---------------------------------------------------------------------------------------------


#pa k se corra en windous

createdb -U postgres -E UTF8 tiendasw
psql -U postgres -d tiendasw -f Proyecto\script\creacion.sql
psql -U postgres -d tiendasw -f Proyecto\script\llenado.sql

$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17"
$env:AS_JAVA = $env:JAVA_HOME
$env:PATH = "$env:JAVA_HOME\bin;C:\glassfish7\bin;$env:PATH"

mvn -f Proyecto\proyectoUII\pom.xml clean verify

$env:TIENDASW_JDBC_URL = "jdbc:postgresql://localhost:5432/tiendasw"
$env:TIENDASW_JDBC_USER = "usrtiendasw"
$env:TIENDASW_JDBC_PASSWORD = "usrtiendasw"
$env:TIENDASW_IMAGES_DIR = "$HOME\tiendasw-images"
New-Item -ItemType Directory -Force -Path $env:TIENDASW_IMAGES_DIR | Out-Null

asadmin.bat start-domain domain1
asadmin.bat deploy Proyecto\proyectoUII\target\proyectoUII-1.0-SNAPSHOT.war

- [Diagnóstico y plan de migración](docs/diagnostico-migracion.md)
- [Registro de cambios (Changelog)](CHANGELOG.md)
- [Informe de migración (PDF)](docs/informe-migracion.pdf) y [fuente editable](docs/informe-migracion.fodt)
- [Presentación (PPTX)](docs/presentacion-migracion.pptx), [Presentación (PDF)](docs/presentacion-migracion.pdf) y [fuente editable](docs/presentacion-migracion.fodp)
