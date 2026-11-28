#!/usr/bin/env bash
# =====================================================================
#  Teste de fumaça (smoke test) do Portal: login, permissões e auditoria.
#  Uso:  scripts/testar-fluxo.sh [URL_BASE]      (padrão http://localhost:8080)
#  Precisa apenas de bash + curl. Deve rodar com o banco recém-criado.
# =====================================================================
set -uo pipefail

BASE="${1:-http://localhost:8080}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
FALHAS=0
NOVO="teste$RANDOM"

ok()    { printf '  \033[32mOK\033[0m    %s\n' "$1"; }
falha() { printf '  \033[31mFALHA\033[0m %s\n' "$1"; FALHAS=$((FALHAS + 1)); }
checa() { if eval "$2"; then ok "$1"; else falha "$1"; fi; }

# Faz login e guarda o cookie de sessão em $TMP/<nome>.txt
login() {
  local jar="$TMP/$1.txt"
  rm -f "$jar"
  curl -s -c "$jar" -b "$jar" "$BASE/app/inicio" -o /dev/null   # Tomcat mostra o login
  curl -s -c "$jar" -b "$jar" -o "$TMP/resposta_login" -w '%{http_code}' \
       --data-urlencode "j_username=$1" --data-urlencode "j_password=$2" \
       "$BASE/j_security_check"
}
# GET autenticado: imprime o corpo; status em $TMP/status
get() {
  curl -s -b "$TMP/$1.txt" -c "$TMP/$1.txt" -L -o "$TMP/corpo" -w '%{http_code}' "$BASE$2" > "$TMP/status"
  cat "$TMP/corpo"
}
status() { cat "$TMP/status"; }
csrf()   { get "$1" "$2" | grep -o 'name="csrf" value="[0-9a-f]*"' | head -1 | sed 's/.*value="//;s/"//'; }

echo "Testando $BASE"

echo "1) Infraestrutura"
checa "/health responde UP" '[[ "$(curl -s "$BASE/health")" == *"\"status\":\"UP\""* ]]'

echo "2) Autenticação"
checa "página protegida sem login mostra a tela de login" \
      '[[ "$(curl -s "$BASE/app/inicio")" == *"j_security_check"* ]]'
login maria 'senha-errada' > /dev/null
checa "senha errada é recusada" 'grep -q "inválidos" "$TMP/resposta_login"'
checa "maria faz login (redireciona)" '[[ "$(login maria "Maria@123")" == 30* ]]'
checa "admin faz login (redireciona)" '[[ "$(login admin "Admin@123")" == 30* ]]'

echo "3) Autorização - usuário comum (maria)"
PAG="$(get maria /app/inicio)"
checa "vê documento público"           '[[ "$PAG" == *"Bem-vindo ao portal"* ]]'
checa "NÃO vê documento só de admin"   '[[ "$PAG" != *"Relatório financeiro"* ]]'
checa "NÃO vê menu de administração"   '[[ "$PAG" != *"/admin/usuarios"* ]]'
get maria "/app/documento?id=3" > /dev/null
checa "abrir doc restrito pela URL => 403" '[[ "$(status)" == 403 ]]'
get maria /admin/usuarios > /dev/null
checa "abrir /admin/usuarios => 403"       '[[ "$(status)" == 403 ]]'

echo "4) Autorização - administrador"
PAG="$(get admin /app/inicio)"
checa "vê documento só de admin"  '[[ "$PAG" == *"Relatório financeiro"* ]]'
checa "vê menu de administração"  '[[ "$PAG" == *"/admin/usuarios"* ]]'
get admin "/app/documento?id=3" > /dev/null
checa "abre doc restrito => 200"  '[[ "$(status)" == 200 ]]'

echo "5) Segurança de formulários (CSRF)"
COD=$(curl -s -b "$TMP/admin.txt" -o /dev/null -w '%{http_code}' \
      --data "acao=criar&login=hacker&nome=X&senha=12345678&papel=admin" "$BASE/admin/usuarios")
checa "POST sem token CSRF => 403" '[[ "$COD" == 403 ]]'

echo "6) Admin cria usuário pela tela e o login funciona"
TOKEN="$(csrf admin /admin/usuarios)"
curl -s -b "$TMP/admin.txt" -o /dev/null \
     --data-urlencode "csrf=$TOKEN" --data-urlencode "acao=criar" --data-urlencode "login=$NOVO" \
     --data-urlencode "nome=Usuário de Teste" --data-urlencode "senha=Teste@1234" \
     --data-urlencode "papel=usuario" "$BASE/admin/usuarios"
checa "novo usuário aparece na lista" '[[ "$(get admin /admin/usuarios)" == *"$NOVO"* ]]'
checa "novo usuário consegue logar"   '[[ "$(login "$NOVO" "Teste@1234")" == 30* ]]'

echo "7) Desativar usuário bloqueia o login"
TOKEN="$(csrf admin /admin/usuarios)"
curl -s -b "$TMP/admin.txt" -o /dev/null --data-urlencode "csrf=$TOKEN" \
     --data-urlencode "acao=desativar" --data-urlencode "login=$NOVO" "$BASE/admin/usuarios"
login "$NOVO" "Teste@1234" > /dev/null
checa "usuário desativado não entra" 'grep -q "inválidos" "$TMP/resposta_login"'

echo "8) Auditoria"
AUD="$(get admin /admin/acessos)"
checa "log registra LOGIN"          '[[ "$AUD" == *"LOGIN"* ]]'
checa "log registra ACESSO_NEGADO"  '[[ "$AUD" == *"ACESSO_NEGADO"* ]]'
checa "log registra USUARIO_CRIADO" '[[ "$AUD" == *"USUARIO_CRIADO"* ]]'

echo "9) Logout"
TOKEN="$(csrf maria /app/inicio)"
curl -s -b "$TMP/maria.txt" -c "$TMP/maria.txt" -o /dev/null --data-urlencode "csrf=$TOKEN" "$BASE/logout"
checa "após sair, volta a pedir login" '[[ "$(get maria /app/inicio)" == *"j_security_check"* ]]'

echo
if [[ $FALHAS -eq 0 ]]; then echo "Todos os testes passaram."; else echo "$FALHAS teste(s) falharam."; exit 1; fi
