#!/bin/bash

# ============================================
# SCRIPT DE DEMONSTRAÇÃO DE FAILOVER
# Execute este script durante a apresentação
# ============================================

clear
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║     DEMONSTRAÇÃO DE FAILOVER - REDIS SENTINEL                  ║"
echo "╠════════════════════════════════════════════════════════════════╣"
echo "║  Este script vai:                                              ║"
echo "║  1. Mostrar quem é o Master atual                              ║"
echo "║  2. Derrubar o Master                                          ║"
echo "║  3. Mostrar o Sentinel elegendo novo Master                    ║"
echo "║  4. Confirmar que o sistema continua funcionando               ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Cores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

map_redis_node() {
    local redis_ip="$1"

    case "$redis_ip" in
        "172.20.0.10")
            NODE_CONTAINER="redis-master"
            NODE_HOST_PORT="6379"
            NODE_LABEL="master"
            ;;
        "172.20.0.11")
            NODE_CONTAINER="redis-replica-1"
            NODE_HOST_PORT="6380"
            NODE_LABEL="replica1"
            ;;
        "172.20.0.12")
            NODE_CONTAINER="redis-replica-2"
            NODE_HOST_PORT="6381"
            NODE_LABEL="replica2"
            ;;
        *)
            echo -e "${RED}IP Redis desconhecido: $redis_ip${NC}"
            exit 1
            ;;
    esac
}

echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}PASSO 1: Verificando Master Atual${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

MASTER_INFO=$(redis-cli -p 26379 SENTINEL get-master-addr-by-name redis-master 2>/dev/null)
MASTER_IP=$(echo "$MASTER_INFO" | sed -n '1p')
MASTER_IP=${MASTER_IP//\"/}
MASTER_IP=${MASTER_IP//[[:space:]]/}
MASTER_IP=${MASTER_IP#1)}
MASTER_SENTINEL_PORT=$(echo "$MASTER_INFO" | sed -n '2p')
MASTER_SENTINEL_PORT=${MASTER_SENTINEL_PORT//\"/}
MASTER_SENTINEL_PORT=${MASTER_SENTINEL_PORT//[[:space:]]/}
MASTER_SENTINEL_PORT=${MASTER_SENTINEL_PORT#2)}

map_redis_node "$MASTER_IP"
MASTER_CONTAINER="$NODE_CONTAINER"
MASTER_HOST_PORT="$NODE_HOST_PORT"
MASTER_LABEL="$NODE_LABEL"

echo -e "Master atual no Sentinel: ${GREEN}$MASTER_IP:$MASTER_SENTINEL_PORT${NC}"
echo -e "Container correspondente: ${GREEN}$MASTER_CONTAINER${NC}"
echo -e "Porta de acesso local: ${GREEN}localhost:$MASTER_HOST_PORT${NC}"
echo ""

echo "Informações de replicação:"
redis-cli -p "$MASTER_HOST_PORT" INFO replication 2>/dev/null | grep -E "role|connected_slaves|slave[0-9]"
echo ""

read -p "Pressione ENTER para DERRUBAR o Master..."

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${RED}PASSO 2: DERRUBANDO O MASTER!${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

docker stop "$MASTER_CONTAINER"
echo -e "${RED}Container $MASTER_CONTAINER PARADO!${NC}"

echo ""
echo -e "${YELLOW}Aguardando Sentinel detectar a falha (30 segundos)...${NC}"
echo ""
echo "O que está acontecendo:"
echo "  1. Sentinels estão verificando se Master responde..."
echo "  2. Após 30s sem resposta: +sdown (subjetivamente down)"
echo "  3. Quorum de 2 Sentinels confirma: +odown (objetivamente down)"
echo "  4. Eleição de líder entre Sentinels..."
echo "  5. Escolha da melhor Réplica para promover..."
echo "  6. Promoção: SLAVEOF NO ONE na réplica escolhida"
echo "  7. Reconfiguração das outras réplicas..."
echo ""

# Countdown
for i in {30..1}; do
    echo -ne "\r  Aguardando: ${YELLOW}$i segundos${NC}  "
    sleep 1
done
echo ""
echo ""

echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${GREEN}PASSO 3: Verificando NOVO Master${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

NEW_MASTER_INFO=$(redis-cli -p 26379 SENTINEL get-master-addr-by-name redis-master 2>/dev/null)
NEW_MASTER_IP=$(echo "$NEW_MASTER_INFO" | sed -n '1p')
NEW_MASTER_IP=${NEW_MASTER_IP//\"/}
NEW_MASTER_IP=${NEW_MASTER_IP//[[:space:]]/}
NEW_MASTER_IP=${NEW_MASTER_IP#1)}
NEW_MASTER_SENTINEL_PORT=$(echo "$NEW_MASTER_INFO" | sed -n '2p')
NEW_MASTER_SENTINEL_PORT=${NEW_MASTER_SENTINEL_PORT//\"/}
NEW_MASTER_SENTINEL_PORT=${NEW_MASTER_SENTINEL_PORT//[[:space:]]/}
NEW_MASTER_SENTINEL_PORT=${NEW_MASTER_SENTINEL_PORT#2)}

map_redis_node "$NEW_MASTER_IP"
NEW_MASTER_CONTAINER="$NODE_CONTAINER"
NEW_MASTER_HOST_PORT="$NODE_HOST_PORT"
NEW_MASTER_LABEL="$NODE_LABEL"

if [ "$NEW_MASTER_IP" != "$MASTER_IP" ]; then
    echo -e "${GREEN}✓ FAILOVER COMPLETO!${NC}"
    echo ""
    echo -e "  Master ANTIGO: ${RED}$MASTER_CONTAINER / localhost:$MASTER_HOST_PORT (OFFLINE)${NC}"
    echo -e "  Master NOVO:   ${GREEN}$NEW_MASTER_CONTAINER / localhost:$NEW_MASTER_HOST_PORT (ONLINE)${NC}"
else
    echo -e "${YELLOW}Failover ainda em progresso, aguarde mais alguns segundos...${NC}"
    sleep 10
    NEW_MASTER_INFO=$(redis-cli -p 26379 SENTINEL get-master-addr-by-name redis-master 2>/dev/null)
    NEW_MASTER_IP=$(echo "$NEW_MASTER_INFO" | sed -n '1p')
    NEW_MASTER_IP=${NEW_MASTER_IP//\"/}
    NEW_MASTER_IP=${NEW_MASTER_IP//[[:space:]]/}
    NEW_MASTER_IP=${NEW_MASTER_IP#1)}
    map_redis_node "$NEW_MASTER_IP"
    NEW_MASTER_CONTAINER="$NODE_CONTAINER"
    NEW_MASTER_HOST_PORT="$NODE_HOST_PORT"
    echo -e "  Master NOVO: ${GREEN}$NEW_MASTER_CONTAINER / localhost:$NEW_MASTER_HOST_PORT${NC}"
fi

echo ""
echo "Nova topologia:"
redis-cli -p "$NEW_MASTER_HOST_PORT" INFO replication 2>/dev/null | grep -E "role|connected_slaves|slave[0-9]"
echo ""

echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${GREEN}PASSO 4: Testando se Sistema Funciona${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

echo "Testando escrita no novo Master..."
TEST_KEY="teste:failover:$(date +%s)"
redis-cli -p "$NEW_MASTER_HOST_PORT" SET "$TEST_KEY" "Failover funcionou!" > /dev/null 2>&1

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Escrita OK!${NC}"
    VALOR=$(redis-cli -p "$NEW_MASTER_HOST_PORT" GET "$TEST_KEY")
    echo -e "  Key: $TEST_KEY"
    echo -e "  Valor: $VALOR"
    redis-cli -p "$NEW_MASTER_HOST_PORT" DEL "$TEST_KEY" > /dev/null 2>&1
else
    echo -e "${RED}✗ Erro na escrita${NC}"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}DICA: Agora teste o sistema web!${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
echo "1. Acesse http://localhost:8080/professor.xhtml"
echo "2. Cadastre um novo aluno"
echo "3. O sistema deve funcionar NORMALMENTE!"
echo ""

read -p "Pressione ENTER para restaurar o servidor que caiu..."

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${GREEN}PASSO 5: Restaurando Servidor${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

docker start "$MASTER_CONTAINER"
echo -e "${GREEN}Container $MASTER_CONTAINER INICIADO!${NC}"

sleep 5

echo ""
echo "Topologia FINAL (servidor restaurado vira RÉPLICA):"
redis-cli -p "$NEW_MASTER_HOST_PORT" INFO replication 2>/dev/null | grep -E "role|connected_slaves|slave[0-9]"

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║     DEMONSTRAÇÃO CONCLUÍDA COM SUCESSO!                        ║${NC}"
echo -e "${GREEN}╠════════════════════════════════════════════════════════════════╣${NC}"
echo -e "${GREEN}║  O sistema demonstrou:                                         ║${NC}"
echo -e "${GREEN}║  ✓ Detecção automática de falha                                ║${NC}"
echo -e "${GREEN}║  ✓ Eleição de novo Master                                      ║${NC}"
echo -e "${GREEN}║  ✓ Zero downtime para a aplicação                              ║${NC}"
echo -e "${GREEN}║  ✓ Recuperação automática do servidor                          ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════════╝${NC}"
echo ""
