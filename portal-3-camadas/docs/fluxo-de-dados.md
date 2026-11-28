# Fluxo de dados: navegador → servidor → banco

## Visão geral

![Fluxo de dados](fluxo-de-dados.svg)

| Passo | De → Para | O que trafega | Onde está configurado |
|---|---|---|---|
| 1 | Navegador → nginx | Requisição HTTP(S) + cookie de sessão | `web/nginx.conf` |
| 2 | nginx → Tomcat | A mesma requisição + `X-Forwarded-For` (IP real) | `web/nginx.conf`, `RemoteIpValve` em `tomcat/context.xml` |
| 3 | Tomcat → MySQL | SQL com parâmetros (`PreparedStatement`) pelo pool de conexões | `Resource jdbc/PortalDB` em `tomcat/context.xml` |
| 4 | MySQL → Tomcat | Linhas das tabelas (já filtradas pela permissão) | `dao/*.java` |
| 5 | Tomcat → nginx | Página HTML gerada pelo JSP | `WEB-INF/views/*.jsp` |
| 6 | nginx → Navegador | Resposta + cabeçalhos de segurança | `web/nginx.conf` |

As credenciais do banco **não** fazem parte do fluxo do usuário: elas entram no Tomcat
por **variáveis de ambiente** quando ele inicia, e só o pool de conexões as usa.

## Passo a passo de um login

![Sequência de login](sequencia-login.svg)

1. O usuário pede uma página protegida (`/app/inicio`).
2. O Tomcat vê que não há sessão autenticada e mostra o formulário de login.
3. O formulário envia usuário e senha para `j_security_check` (nginx limita a 10 tentativas por minuto por IP).
4. O **Realm** do Tomcat busca o hash da senha na view `v_usuarios_ativos` (usuários desativados nem aparecem) e confere.
5. O Realm busca os **papéis** do usuário em `usuario_papel`.
6. O Tomcat cria uma sessão nova (ID trocado, contra *session fixation*) e redireciona para a página pedida.
7. Em cada requisição seguinte, o `web.xml` decide se o papel pode acessar aquela URL e o código confere a permissão de cada documento.
8. Tentativas sem permissão recebem **403** e ficam gravadas em `log_acessos`.

> Os diagramas são gerados a partir dos arquivos `.mmd` (Mermaid). Para editar:
> altere o `.mmd` e rode `npx -p @mermaid-js/mermaid-cli mmdc -i fluxo-de-dados.mmd -o fluxo-de-dados.svg`.
