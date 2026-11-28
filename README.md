# Participantes:

### Alan Oliveira Rocha: 2500557
### Gustavo Palomo Moura: 2500355
### João Carlos Vieira do Nascimento: 2501305
### Lucas Keiji Kuada: 2500169
### Mário Nascimento Martins: 2500954

# Portal 3 Camadas

Um sistema web simples **com login e permissões**, montado como se estivesse na nuvem:
três camadas separadas, cada uma no seu "servidor", conversando por rede.

| Camada | Tecnologia | Papel | Pasta |
|---|---|---|---|
| **1 · Dados** | MySQL 8 | Guarda usuários, papéis, documentos e auditoria | [`db/`](db) |
| **2 · Aplicação** | Tomcat 10.1 + Java 17 (Servlets/JSP) | Faz login, decide permissões e gera as páginas | [`app/`](app), [`tomcat/`](tomcat) |
| **3 · Acesso web** | nginx | Porta de entrada: recebe o navegador e repassa ao Tomcat | [`web/`](web) |

## O que o sistema faz

É um **portal de documentos internos**:

- Todo mundo precisa **fazer login** (autenticação).
- **Usuário comum** (`maria`) vê apenas os documentos públicos.
- **Administrador** (`admin`) vê **todos** os documentos e também pode:
  publicar documentos, criar/desativar usuários e ver a **auditoria** de acessos.
- Se um usuário comum tentar abrir uma página ou documento de admin (até digitando a URL),
  recebe **403 – Acesso negado**, e a tentativa fica registrada.

| Usuário comum | Administrador | Acesso negado |
|---|---|---|
| ![usuário](docs/img/2-usuario-comum.png) | ![admin](docs/img/4-admin.png) | ![403](docs/img/3-acesso-negado.png) |

### Matriz de permissões

| Ação | Sem login | `usuario` | `admin` |
|---|:-:|:-:|:-:|
| Ver tela de login, `/health` | ✅ | ✅ | ✅ |
| Listar e abrir documentos **públicos** | ❌ | ✅ | ✅ |
| Abrir documentos **restritos** | ❌ | ❌ (403) | ✅ |
| Publicar documento (`/admin/documentos`) | ❌ | ❌ (403) | ✅ |
| Criar / desativar usuários (`/admin/usuarios`) | ❌ | ❌ (403) | ✅ |
| Ver auditoria (`/admin/acessos`) | ❌ | ❌ (403) | ✅ |

## Fluxo de dados

![Fluxo de dados: navegador → nginx → Tomcat → MySQL](docs/fluxo-de-dados.svg)

O detalhe passo a passo (inclusive o diagrama de sequência do login) está em
[`docs/fluxo-de-dados.md`](docs/fluxo-de-dados.md).

---

## Como rodar (recomendado: Docker)

Você só precisa do **Docker Desktop** (Windows/Mac) ou **Docker Engine** (Linux).

```bash
# 1. Crie seu arquivo de segredos a partir do modelo e TROQUE as senhas
cp .env.example .env

# 2. Suba as 3 camadas (a primeira vez demora: baixa imagens e compila)
docker compose up -d --build

# 3. Acompanhe até aparecer "Server startup"
docker compose logs -f app
```

Abra **http://localhost:8080** e entre com:

| Usuário | Senha | Papel |
|---|---|---|
| `admin` | `Admin@123` | administrador |
| `maria` | `Maria@123` | usuário comum |

> ⚠️ São usuários de **demonstração**. Troque as senhas ou desative-os antes de usar de verdade.

Testar tudo automaticamente (login, permissões, CSRF, auditoria):

```bash
scripts/testar-fluxo.sh http://localhost:8080
```

Comandos úteis:

```bash
docker compose ps                 # estado e saúde das 3 camadas
curl http://localhost:8080/health # {"status":"UP","banco":"UP",...}
docker compose stop app           # simule a queda do servidor (o nginx mostra página amigável)
docker compose down               # desliga tudo (os dados ficam no volume)
docker compose down -v            # desliga e APAGA o banco (recria do zero na próxima subida)
```

## Como rodar sem Docker (instalação manual)

Útil para entender cada peça. Requer **Java 17+**, **MySQL 8**, **Tomcat 10.1** e **Maven**.

```bash
# 1) Banco
mysql -u root -p < db/01-schema.sql
export DB_USER=portal_app DB_PASSWORD='uma-senha-forte'
MYSQL_ROOT_PASSWORD='senha-do-root' bash db/02-criar-usuario-app.sh

# 2) Compilar a aplicação (gera app/target/portal.war e o driver em app/target/tomcat-lib/)
cd app && mvn package && cd ..

# 3) Instalar no Tomcat ($CATALINA_HOME = pasta do Tomcat)
cp app/target/tomcat-lib/*.jar   $CATALINA_HOME/lib/
cp tomcat/setenv.sh              $CATALINA_HOME/bin/
mkdir -p $CATALINA_HOME/conf/Catalina/localhost
cp tomcat/context.xml            $CATALINA_HOME/conf/Catalina/localhost/ROOT.xml
rm -rf $CATALINA_HOME/webapps/ROOT
cp app/target/portal.war         $CATALINA_HOME/webapps/ROOT.war

# 4) Iniciar com as variáveis de ambiente
export DB_HOST=localhost DB_USER=portal_app DB_PASSWORD='uma-senha-forte'
$CATALINA_HOME/bin/catalina.sh run
```

Acesse http://localhost:8080 (sem o nginx; para usá-lo, adapte `web/nginx.conf` trocando `app:8080` por `localhost:8080`).

No Windows, use `setenv.bat` com `set CATALINA_OPTS=%CATALINA_OPTS% -Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource` e `set DB_PASSWORD=...` antes de `catalina.bat run`.

---

## Configuração por variáveis de ambiente

Nenhuma senha está no código. O `tomcat/context.xml` usa `${VARIAVEL}` e o
`tomcat/setenv.sh` liga o recurso do Tomcat que lê essas variáveis do ambiente
(`EnvironmentPropertySource`).

| Variável | Obrigatória | Padrão | Para que serve |
|---|:-:|---|---|
| `DB_PASSWORD` | ✅ | — | Senha do usuário da aplicação no MySQL |
| `DB_USER` | ✅ | — | Usuário da aplicação (permissões mínimas) |
| `DB_ROOT_PASSWORD` | ✅ (Docker) | — | Senha do root, usada só na criação do banco |
| `DB_HOST` | | `localhost` (`db` no Docker) | Endereço do MySQL |
| `DB_PORT` | | `3306` | Porta do MySQL |
| `DB_NAME` | | `portal` | Nome do banco (se mudar, ajuste também o SQL) |
| `DB_PARAMS` | | `useSSL=false&allowPublicKeyRetrieval=true` | Parâmetros JDBC. Em produção: `sslMode=REQUIRED` |
| `DB_POOL_MAX` | | `20` | Máximo de conexões simultâneas com o banco |
| `JAVA_MEMORIA` | | `-Xms256m -Xmx512m` | Memória da JVM do Tomcat |
| `PORTA_WEB` | | `8080` | Porta publicada no seu computador |

Trecho do `context.xml`:

```xml
<Resource name="jdbc/PortalDB" type="javax.sql.DataSource"
          url="jdbc:mysql://${DB_HOST:-localhost}:${DB_PORT:-3306}/${DB_NAME:-portal}?..."
          username="${DB_USER}"
          password="${DB_PASSWORD}" ... />
```

## Como funcionam o login e as permissões

**Autenticação (quem é você?)** — feita pelo próprio Tomcat, sem código de login na aplicação:

1. `web.xml` declara `<auth-method>FORM</auth-method>` e a página `login.jsp`.
2. O `DataSourceRealm` do `context.xml` busca o usuário na view `v_usuarios_ativos`
   (usuário desativado não consegue entrar) e os papéis em `usuario_papel`.
3. A senha é conferida contra um **hash PBKDF2-SHA512 com salt** (`SecretKeyCredentialHandler`); a senha em texto nunca é guardada.
4. O `LockOutRealm` bloqueia a conta por 5 minutos após 5 erros, e o nginx limita tentativas por IP.

**Autorização (o que você pode fazer?)** — em dois níveis:

1. **Por URL**, no `web.xml`: `/app/*` exige papel `usuario` ou `admin`; `/admin/*` exige `admin`.
2. **Por dado**, no código: a lista de documentos é filtrada no SQL e o `DocumentoServlet`
   confere se o documento é restrito antes de mostrar. Isso impede que alguém "chute" um id na URL.

## Estrutura do repositório

```
.
├── README.md
├── docker-compose.yml           # as 3 camadas + redes pública/privada
├── .env.example                 # modelo de variáveis (copie para .env)
├── db/
│   ├── 01-schema.sql            # cria tabelas, view e dados de exemplo
│   └── 02-criar-usuario-app.sh  # cria o usuário do banco com a senha do .env
├── tomcat/
│   ├── context.xml              # pool de conexões, Realm de login, válvulas (XML do Tomcat)
│   └── setenv.sh                # liga a leitura de variáveis de ambiente
├── app/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/br/com/exemplo/portal/
│       │   ├── infra/           # conexão, hash de senha, CSRF, escape HTML
│       │   ├── modelo/          # Documento, Usuario, Acesso
│       │   ├── dao/             # acesso ao banco (PreparedStatement)
│       │   └── web/             # servlets e filtros
│       └── webapp/
│           ├── WEB-INF/web.xml  # regras de autenticação e autorização
│           ├── WEB-INF/views/   # páginas JSP (não acessíveis diretamente)
│           ├── login.jsp
│           └── static/estilo.css
├── web/
│   ├── nginx.conf               # proxy reverso, limites e cabeçalhos de segurança
│   └── indisponivel.html        # página mostrada se o Tomcat cair
├── scripts/
│   ├── testar-fluxo.sh          # teste automático de ponta a ponta
│   └── gerar-hash-senha.sh      # gera hash para inserir usuário direto no banco
└── docs/
    ├── fluxo-de-dados.md        # desenho e explicação do fluxo
    ├── fluxo-de-dados.svg / .mmd
    ├── sequencia-login.svg / .mmd
    ├── problemas-comuns-na-nuvem.md
    └── img/                     # capturas de tela
```

## Problemas comuns na nuvem

Servidor que cai, banco lento e falhas de segurança, e o que este projeto faz para cada um:
veja [`docs/problemas-comuns-na-nuvem.md`](docs/problemas-comuns-na-nuvem.md).

## Levando para uma nuvem de verdade

| Aqui (local) | Na nuvem (exemplo AWS / Azure / GCP) |
|---|---|
| Container `db` | Banco gerenciado: RDS / Azure Database for MySQL / Cloud SQL |
| Container `app` | ECS ou EKS / App Service ou AKS / Cloud Run ou GKE, com 2+ instâncias |
| Container `web` (nginx) | Load Balancer (ALB / Application Gateway / Cloud Load Balancing) com HTTPS |
| Arquivo `.env` | Secrets Manager / Key Vault / Secret Manager |
| Rede `privada` | Sub-rede privada (VPC/VNet) + Security Group liberando só a porta 3306 para o app |
| `restart` + `/health` | Health check do balanceador + auto-recuperação do orquestrador |
