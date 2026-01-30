#!/bin/bash
set -e

mvn clean package javafx:jlink

mkdir -p target/jpackage/input
cp target/spm-1.0.0.jar target/jpackage/input/
cp ~/.m2/repository/com/mysql/mysql-connector-j/9.3.0/mysql-connector-j-9.3.0.jar target/jpackage/input/

jpackage \
  --type deb \
  --name SPM \
  --app-version 1.0.0 \
  --vendor "Sakurai Software" \
  --input target/jpackage/input \
  --module com.rosan/com.rosan.spm.App \
  --runtime-image target/image \
  --dest target/installer \
  --java-options "-Dspm.config=/etc/spm/spmdb.properties"

