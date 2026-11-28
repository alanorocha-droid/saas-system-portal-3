# =====================================================================
#  Imagem da Camada 2 (aplicação): Tomcat + Portal
#  Construída em dois estágios: (1) compila com Maven, (2) só roda.
#  Contexto de build = raiz do repositório (ver docker-compose.yml).
# =====================================================================

# ---------- Estágio 1: compilar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY app/pom.xml .
RUN mvn -q -B dependency:go-offline
COPY app/src ./src
RUN mvn -q -B package

# ---------- Estágio 2: executar ----------
FROM tomcat:10.1-jdk17-temurin

# Remove apps de exemplo do Tomcat (menos superfície de ataque)
RUN rm -rf /usr/local/tomcat/webapps/* /usr/local/tomcat/webapps.dist

# Driver JDBC do MySQL fica na lib do Tomcat (quem conecta é o Tomcat)
COPY --from=build /build/target/tomcat-lib/*.jar /usr/local/tomcat/lib/

# Configuração com variáveis de ambiente (nenhuma senha aqui dentro)
COPY tomcat/setenv.sh   /usr/local/tomcat/bin/setenv.sh
COPY tomcat/context.xml /usr/local/tomcat/conf/Catalina/localhost/ROOT.xml

# A aplicação, publicada na raiz do site (/)
COPY --from=build /build/target/portal.war /usr/local/tomcat/webapps/ROOT.war

# Não rodar como root
RUN groupadd -r tomcat && useradd -r -g tomcat -d /usr/local/tomcat tomcat \
 && chown -R tomcat:tomcat /usr/local/tomcat
USER tomcat

EXPOSE 8080

# Docker verifica sozinho se a aplicação está saudável
HEALTHCHECK --interval=15s --timeout=3s --start-period=40s --retries=3 \
  CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/8080 && printf "GET /health HTTP/1.0\r\n\r\n" >&3 && grep -q "\"status\":\"UP\"" <&3'

CMD ["catalina.sh", "run"]
