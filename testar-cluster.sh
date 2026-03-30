#!/bin/bash

# ============================================
# Script de Teste do Cluster Redis com Sentinel
# ============================================

echo "=========================================="
echo "     TESTE DO CLUSTER REDIS COM SENTINEL"
echo "=========================================="
echo ""

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Função para verificar status
check_status() {
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[OK]${NC}"
    else
        echo -e "${RED}[FALHOU]${NC}"
    fi
}

echo "1. Verificando conexão com o MASTER (porta 6379)..."
redis-cli -p 6379 ping > /dev/null 2>&1
check_status

echo ""
echo "2. Verificando conexão com REPLICA 1 (porta 6380)..."
redis-cli -p 6380 ping > /dev/null 2>&1
check_status

echo ""
echo "3. Verificando conexão com REPLICA 2 (porta 6381)..."
redis-cli -p 6381 ping > /dev/null 2>&1
check_status

echo ""
echo "4. Verificando SENTINEL 1 (porta 26379)..."
redis-cli -p 26379 ping > /dev/null 2>&1
check_status

echo ""
echo "5. Verificando SENTINEL 2 (porta 26380)..."
redis-cli -p 26380 ping > /dev/null 2>&1
check_status

echo ""
echo "6. Verificando SENTINEL 3 (porta 26381)..."
redis-cli -p 26381 ping > /dev/null 2>&1
check_status

echo ""
echo "=========================================="
echo "     INFORMAÇÕES DO MASTER"
echo "=========================================="
echo ""
echo "Role do nó na porta 6379:"
redis-cli -p 6379 INFO replication | grep role

echo ""
echo "Réplicas conectadas:"
redis-cli -p 6379 INFO replication | grep connected_slaves

echo ""
echo "=========================================="
echo "     INFORMAÇÕES DO SENTINEL"
echo "=========================================="
echo ""
echo "Master monitorado pelo Sentinel:"
redis-cli -p 26379 SENTINEL master redis-master | head -20

echo ""
echo "=========================================="
echo "     TESTE DE ESCRITA E LEITURA"
echo "=========================================="
echo ""

echo "Escrevendo chave de teste no MASTER..."
redis-cli -p 6379 SET teste:cluster "Cluster funcionando!" > /dev/null
check_status

echo ""
echo "Lendo chave da REPLICA 1..."
VALOR=$(redis-cli -p 6380 GET teste:cluster)
echo "Valor: $VALOR"
check_status

echo ""
echo "Lendo chave da REPLICA 2..."
VALOR=$(redis-cli -p 6381 GET teste:cluster)
echo "Valor: $VALOR"
check_status

echo ""
echo "Removendo chave de teste..."
redis-cli -p 6379 DEL teste:cluster > /dev/null
check_status

echo ""
echo "=========================================="
echo "     TESTE CONCLUÍDO"
echo "=========================================="
echo ""
echo -e "${YELLOW}Para simular failover do Master:${NC}"
echo "  docker stop redis-master"
echo ""
echo -e "${YELLOW}Para verificar novo master após failover:${NC}"
echo "  redis-cli -p 26379 SENTINEL get-master-addr-by-name redis-master"
echo ""
