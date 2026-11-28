# Problemas comuns na nuvem (e como este projeto se prepara para eles)

Colocar um sistema "na nuvem" não significa que ele nunca vai falhar. Significa que ele roda
em máquinas de outra empresa, ligadas por rede, e **qualquer peça pode falhar a qualquer
momento**. O segredo é planejar para a falha. Os quatro problemas mais comuns:

## 1. O servidor cai

**Sintoma:** o site para de responder ou mostra "502 Bad Gateway".
**Causas típicas:** falta de memória (a JVM estoura o `-Xmx`), um bug que trava a aplicação,
a máquina virtual é reiniciada pelo provedor, um deploy com erro.

**O que este projeto faz:**
- `restart: unless-stopped` no `docker-compose.yml`: se o Tomcat morrer, o Docker sobe de novo.
- Endpoint **`/health`** + `HEALTHCHECK` no `Dockerfile`: o orquestrador sabe quando a aplicação está doente, mesmo que o processo ainda exista.
- O nginx mostra uma página amigável (`indisponivel.html`) em vez de um erro cru.
- Memória da JVM configurável (`JAVA_MEMORIA`) para caber na máquina contratada.

**Na nuvem de verdade:** rodar **2 ou mais instâncias** do Tomcat atrás de um balanceador de carga
(em zonas de disponibilidade diferentes), para que a queda de uma não derrube o sistema.
Para isso a sessão precisa ser compartilhada (Redis, ou sessões "grudadas" no balanceador).

## 2. O banco fica lento (ou fora do ar)

**Sintoma:** páginas demoram muito, depois começam a dar erro 500.
**Causas típicas:** consultas sem índice, tabelas crescendo sem controle, conexões demais
abertas ao mesmo tempo, disco cheio, a instância do banco é pequena demais.

**O que este projeto faz:**
- **Pool de conexões** com limite (`maxTotal`): a aplicação não afoga o banco com conexões.
- **Timeouts** em todo lugar (`connectTimeout`, `socketTimeout`, `maxWaitMillis`, `proxy_read_timeout`): é melhor falhar rápido e mostrar uma mensagem do que travar o usuário por minutos.
- `testOnBorrow` + `validationQuery`: se o banco reiniciar, o pool descarta conexões mortas e se recupera sozinho (testado: o `/health` volta a `UP` sem reiniciar o Tomcat).
- **Índices** nas colunas filtradas (`visibilidade`, `quando`, `login`).
- `/health` mede a latência do banco (`latenciaBancoMs`), útil para alarmes.

**Na nuvem de verdade:** usar banco gerenciado (Amazon RDS, Azure Database, Cloud SQL) com
backup automático, monitorar consultas lentas (*slow query log*), criar réplicas de leitura
se o volume crescer e fazer *backup* testado (backup que nunca foi restaurado não é backup).

## 3. Falha de segurança

**Sintoma:** acesso indevido a dados, contas invadidas, vazamento de senhas.
**Causas típicas:** senha no código ou no GitHub, banco exposto para a internet, SQL Injection,
senhas fracas ou guardadas em texto puro, falta de HTTPS, permissões demais.

**O que este projeto faz:**
- **Segredos fora do código**: senha do banco vem de variável de ambiente; `.env` está no `.gitignore`.
- **Banco em rede privada** (`internal: true`), sem porta publicada. Só o Tomcat fala com ele.
- **Menor privilégio**: o usuário `portal_app` só pode `SELECT/INSERT/UPDATE`, não pode apagar tabelas.
- **Senhas com hash PBKDF2** (210 mil iterações + salt) e **bloqueio após 5 tentativas** (`LockOutRealm`) + **limite de taxa** no nginx.
- `PreparedStatement` em todas as consultas (contra SQL Injection), escape de HTML (contra XSS), token CSRF nos formulários.
- **Autorização em duas camadas**: por URL (`web.xml`) e por objeto (cada documento é checado).
- **Auditoria**: logins e acessos negados ficam em `log_acessos`.

**Na nuvem de verdade:** HTTPS obrigatório (certificado no balanceador), `sslMode=REQUIRED`
na conexão com o banco, segredos num cofre (Secrets Manager / Key Vault), WAF na frente do site,
atualização frequente das imagens (Tomcat e MySQL recebem correções de segurança).

## 4. Configuração diferente entre ambientes

**Sintoma:** "na minha máquina funciona". O deploy em produção quebra.
**O que este projeto faz:** o mesmo `.war` e a mesma imagem rodam em qualquer ambiente; só mudam
as **variáveis de ambiente**. Toda a infraestrutura está descrita em arquivos (`docker-compose.yml`,
`Dockerfile`, `context.xml`), que podem ser revisados e versionados como código.

---

**Resumo:** servidores caem, bancos ficam lentos e atacantes tentam entrar. Um sistema bem
preparado para a nuvem **detecta** (health check, logs, auditoria), **limita o estrago**
(timeouts, pool, rede privada, menor privilégio) e **se recupera sozinho** (restart, pool que se reconecta).
