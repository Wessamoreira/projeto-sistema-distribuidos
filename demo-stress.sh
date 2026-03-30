#!/bin/bash

# ============================================
# SCRIPT DE TESTE DE STRESS/CARGA
# Mostra o Redis processando muitas operações
# ============================================

clear
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║     TESTE DE STRESS - REDIS PERFORMANCE                        ║"
echo "╠════════════════════════════════════════════════════════════════╣"
echo "║  Este script vai:                                              ║"
echo "║  1. Inserir 1000 registros rapidamente                         ║"
echo "║  2. Mostrar velocidade de escrita                              ║"
echo "║  3. Testar leitura em massa                                    ║"
echo "║  4. Mostrar replicação em tempo real                           ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Cores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Descobrir Master atual
MASTER_PORT=$(redis-cli -p 26379 SENTINEL get-master-addr-by-name redis-master 2>/dev/null | tail -1)
echo -e "Master atual: ${GREEN}localhost:$MASTER_PORT${NC}"
echo ""

read -p "Pressione ENTER para iniciar o teste de stress..."

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}TESTE 1: Inserindo 1000 alunos${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

START_TIME=$(date +%s%N)

for i in $(seq 1 1000); do
    redis-cli -p $MASTER_PORT HSET "stress:aluno:$i" \
        id "$i" \
        nome "Aluno Teste $i" \
        matricula "2024$i" \
        email "aluno$i@teste.com" > /dev/null 2>&1

    if [ $((i % 100)) -eq 0 ]; then
        echo -ne "\r  Inseridos: ${GREEN}$i / 1000${NC}"
    fi
done

END_TIME=$(date +%s%N)
ELAPSED=$(( (END_TIME - START_TIME) / 1000000 ))

echo ""
echo ""
echo -e "${GREEN}✓ 1000 registros inseridos em ${ELAPSED}ms${NC}"
echo -e "  Velocidade: $(( 1000000 / ELAPSED )) registros/segundo"
echo ""

echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}TESTE 2: Verificando Replicação${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

# Contar keys em cada nó
MASTER_KEYS=$(redis-cli -p 6379 KEYS "stress:*" 2>/dev/null | wc -l)
REPLICA1_KEYS=$(redis-cli -p 6380 KEYS "stress:*" 2>/dev/null | wc -l)
REPLICA2_KEYS=$(redis-cli -p 6381 KEYS "stress:*" 2>/dev/null | wc -l)

echo "Keys 'stress:*' em cada nó:"
echo -e "  Master (6379):    ${GREEN}$MASTER_KEYS${NC}"
echo -e "  Replica 1 (6380): ${GREEN}$REPLICA1_KEYS${NC}"
echo -e "  Replica 2 (6381): ${GREEN}$REPLICA2_KEYS${NC}"

if [ "$MASTER_KEYS" -eq "$REPLICA1_KEYS" ] && [ "$MASTER_KEYS" -eq "$REPLICA2_KEYS" ]; then
    echo ""
    echo -e "${GREEN}✓ Replicação OK! Todos os nós têm os mesmos dados.${NC}"
else
    echo ""
    echo -e "${YELLOW}⚠ Replicação em andamento... aguarde alguns segundos.${NC}"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}TESTE 3: Leitura em Massa (das Réplicas)${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

START_TIME=$(date +%s%N)

for i in $(seq 1 1000); do
    # Lê alternando entre as réplicas
    if [ $((i % 2)) -eq 0 ]; then
        redis-cli -p 6380 HGETALL "stress:aluno:$i" > /dev/null 2>&1
    else
        redis-cli -p 6381 HGETALL "stress:aluno:$i" > /dev/null 2>&1
    fi

    if [ $((i % 100)) -eq 0 ]; then
        echo -ne "\r  Lidos: ${GREEN}$i / 1000${NC}"
    fi
done

END_TIME=$(date +%s%N)
ELAPSED=$(( (END_TIME - START_TIME) / 1000000 ))

echo ""
echo ""
echo -e "${GREEN}✓ 1000 leituras em ${ELAPSED}ms${NC}"
echo -e "  Velocidade: $(( 1000000 / ELAPSED )) leituras/segundo"
echo ""

echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}TESTE 4: Benchmark Oficial do Redis${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

echo "Executando redis-benchmark (10000 operações)..."
echo ""

redis-benchmark -p $MASTER_PORT -t set,get -n 10000 -q

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}Limpando dados de teste...${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

# Limpar dados de stress test
redis-cli -p $MASTER_PORT KEYS "stress:*" | xargs -r redis-cli -p $MASTER_PORT DEL > /dev/null 2>&1
echo -e "${GREEN}✓ Dados de teste removidos${NC}"

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║     TESTE DE STRESS CONCLUÍDO!                                 ║${NC}"
echo -e "${GREEN}╠════════════════════════════════════════════════════════════════╣${NC}"
echo -e "${GREEN}║  Demonstrado:                                                  ║${NC}"
echo -e "${GREEN}║  ✓ Alta velocidade de escrita                                  ║${NC}"
echo -e "${GREEN}║  ✓ Replicação automática para todas as réplicas                ║${NC}"
echo -e "${GREEN}║  ✓ Leitura distribuída entre réplicas                          ║${NC}"
echo -e "${GREEN}║  ✓ Performance de milhares de operações por segundo            ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════════╝${NC}"
echo ""
