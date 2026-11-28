#!/bin/bash
# =====================================================================
#  Cria o usuário que a APLICAÇÃO usa para falar com o banco.
#
#  - A senha vem da variável de ambiente DB_PASSWORD (arquivo .env),
#    nunca fica escrita no código.
#  - Princípio do menor privilégio: a aplicação só pode
#    SELECT / INSERT / UPDATE. Não pode apagar tabelas, nem criar usuários.
#
#  No Docker: roda sozinho na primeira subida do MySQL.
#  Sem Docker:
#     export DB_USER=portal_app DB_PASSWORD='sua-senha-forte'
#     MYSQL_ROOT_PASSWORD='senha-do-root' bash db/02-criar-usuario-app.sh
# =====================================================================
set -eo pipefail   # (sem -u: o entrypoint do MySQL pode executar este arquivo via "source")

: "${DB_USER:?Defina DB_USER}"
: "${DB_PASSWORD:?Defina DB_PASSWORD}"
: "${MYSQL_ROOT_PASSWORD:?Defina MYSQL_ROOT_PASSWORD}"

# A senha é passada por variável de ambiente (MYSQL_PWD) para não
# aparecer na lista de processos (ps aux).
MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot <<SQL
CREATE USER IF NOT EXISTS '${DB_USER}'@'%' IDENTIFIED BY '${DB_PASSWORD}';
GRANT SELECT, INSERT, UPDATE ON portal.* TO '${DB_USER}'@'%';
FLUSH PRIVILEGES;
SQL

echo "Usuário de aplicação '${DB_USER}' criado com permissões mínimas."
