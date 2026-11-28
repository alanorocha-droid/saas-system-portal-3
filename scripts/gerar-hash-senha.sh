#!/usr/bin/env bash
# Gera o hash de uma senha no formato que o Tomcat usa no login
# (para inserir usuários direto no banco, sem passar pela tela de admin).
#
# Uso:  scripts/gerar-hash-senha.sh 'MinhaSenha@2026'
#
# Usa o container "app" se estiver rodando; senão, o digest.sh de um Tomcat
# local (defina CATALINA_HOME).
set -euo pipefail
SENHA="${1:?Uso: $0 'senha'}"
ARGS=(-a PBKDF2WithHmacSHA512 -i 210000 -s 16 -k 256 -h org.apache.catalina.realm.SecretKeyCredentialHandler)

if docker compose ps --status running app >/dev/null 2>&1 && [ -n "$(docker compose ps -q app 2>/dev/null)" ]; then
  SAIDA=$(docker compose exec -T app /usr/local/tomcat/bin/digest.sh "${ARGS[@]}" "$SENHA")
else
  SAIDA=$("${CATALINA_HOME:?Defina CATALINA_HOME ou suba o docker compose}/bin/digest.sh" "${ARGS[@]}" "$SENHA")
fi
# saída do digest.sh: "senha:hash"  -> mostramos só o hash
echo "${SAIDA##*:}"
