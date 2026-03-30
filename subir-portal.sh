#!/usr/bin/env bash

set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "Uso: ./subir-portal.sh acesso|administrativo|professor|aluno"
  exit 1
fi

case "$1" in
  acesso)
    MODULE="portal-acesso"
    PORT="8083"
    ;;
  administrativo)
    MODULE="portal-administrativo"
    PORT="8082"
    ;;
  professor)
    MODULE="portal-professor"
    PORT="8080"
    ;;
  aluno)
    MODULE="portal-aluno"
    PORT="8081"
    ;;
  *)
    echo "Portal inválido: $1"
    echo "Use: acesso|administrativo|professor|aluno"
    exit 1
    ;;
esac

if lsof -ti tcp:"$PORT" >/dev/null 2>&1; then
  echo "A porta $PORT já está em uso. Feche o processo antes de subir o $MODULE."
  echo "Sugestão: lsof -nP -iTCP:$PORT -sTCP:LISTEN"
  exit 1
fi

echo "Instalando portal-commons atualizado no Maven local..."
mvn -q -pl portal-commons -DskipTests install

echo "Subindo $MODULE com perfil prod..."
mvn -f "$MODULE/pom.xml" spring-boot:run -Dspring-boot.run.profiles=prod
