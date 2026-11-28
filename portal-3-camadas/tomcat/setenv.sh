#!/bin/sh
# Copiado para $CATALINA_HOME/bin/setenv.sh — o Tomcat executa ao iniciar.
#
# Liga a substituição de ${VARIAVEL} nos arquivos XML do Tomcat usando
# variáveis de ambiente. É isso que permite deixar a senha do banco FORA
# do código e fora do context.xml.
CATALINA_OPTS="$CATALINA_OPTS -Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"

# Memória da JVM (ajuste conforme o tamanho da máquina na nuvem)
CATALINA_OPTS="$CATALINA_OPTS ${JAVA_MEMORIA:--Xms256m -Xmx512m}"

# Fuso horário da aplicação
CATALINA_OPTS="$CATALINA_OPTS -Duser.timezone=America/Sao_Paulo"
export CATALINA_OPTS
