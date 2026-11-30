# Resultados de Benchmark — Sistema de Gestão Escolar

- **Data/Hora da Execução:** 2026-11-30 00:23:23
- **Sistema Operacional:** Windows 11 (amd64) — versão 10.0
- **Versão do Java / JVM:** 24.0.1 (Java HotSpot(TM) 64-Bit Server VM)
- **Núcleos Lógicos Disponíveis:** 8
- **Memória Heap Máxima (JVM):** 4032 MB
- **Protocolo de Medição:** 2 rodada(s) de warmup descartada(s) + 5 medições cronometradas por cenário

## Etapa 1 — Geração de Arquivos CSV (Sequencial vs. Concorrente)

| Cenário / Volume | Execução | Média (ms) | Mediana (ms) | Desvio Padrão (ms) | CV (%) | Vazão | Speedup | Eficiência |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Pequeno (1k) | Sequencial | 1.80 | 1.91 | 0.28 | 15.4% | 556960 linhas/s | 1.00x | 100.0% |
| Pequeno (1k) | 1 thread(s) | 3.61 | 3.55 | 0.26 | 7.2% | 277393 linhas/s | 0.50x | 49.8% |
| Pequeno (1k) | 2 thread(s) | 5.08 | 4.89 | 0.40 | 7.9% | 196775 linhas/s | 0.35x | 17.7% |
| Pequeno (1k) | 4 thread(s) | 6.80 | 5.78 | 2.50 | 36.8% | 146981 linhas/s | 0.26x | 6.6% |
| Pequeno (1k) | 8 thread(s) | 10.09 | 10.08 | 0.75 | 7.4% | 99097 linhas/s | 0.18x | 2.2% |
| Médio (100k) | Sequencial | 23.70 | 22.15 | 3.71 | 15.6% | 4219402 linhas/s | 1.00x | 100.0% |
| Médio (100k) | 1 thread(s) | 25.60 | 24.75 | 3.07 | 12.0% | 3906802 linhas/s | 0.93x | 92.6% |
| Médio (100k) | 2 thread(s) | 17.16 | 16.62 | 1.82 | 10.6% | 5826121 linhas/s | 1.38x | 69.0% |
| Médio (100k) | 4 thread(s) | 15.62 | 14.35 | 2.54 | 16.3% | 6400238 linhas/s | 1.52x | 37.9% |
| Médio (100k) | 8 thread(s) | 17.52 | 16.86 | 1.07 | 6.1% | 5708134 linhas/s | 1.35x | 16.9% |
| Grande (1M) | Sequencial | 178.15 | 174.78 | 7.40 | 4.2% | 5613106 linhas/s | 1.00x | 100.0% |
| Grande (1M) | 1 thread(s) | 314.01 | 277.10 | 129.58 | 41.3% | 3184651 linhas/s | 0.57x | 56.7% |
| Grande (1M) | 2 thread(s) | 173.01 | 142.57 | 54.76 | 31.6% | 5780111 linhas/s | 1.03x | 51.5% |
| Grande (1M) | 4 thread(s) | 112.42 | 110.44 | 7.20 | 6.4% | 8894963 linhas/s | 1.58x | 39.6% |
| Grande (1M) | 8 thread(s) | 105.71 | 104.51 | 4.70 | 4.4% | 9459607 linhas/s | 1.69x | 21.1% |

## Etapa 2 — Leitura e Parsing de CSV (Sequencial vs. Concorrente)

| Cenário / Volume | Execução | Média (ms) | Mediana (ms) | Desvio Padrão (ms) | CV (%) | Vazão | Speedup | Eficiência |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Pequeno (1k) | Sequencial | 3.71 | 3.40 | 0.81 | 21.7% | 269420 linhas/s | 1.00x | 100.0% |
| Pequeno (1k) | 1 thread(s) | 4.19 | 4.54 | 0.82 | 19.6% | 238500 linhas/s | 0.89x | 88.5% |
| Pequeno (1k) | 2 thread(s) | 4.38 | 4.25 | 0.53 | 12.2% | 228130 linhas/s | 0.85x | 42.3% |
| Pequeno (1k) | 4 thread(s) | 3.16 | 3.14 | 0.10 | 3.3% | 316440 linhas/s | 1.17x | 29.4% |
| Pequeno (1k) | 8 thread(s) | 3.26 | 3.16 | 0.32 | 9.8% | 306986 linhas/s | 1.14x | 14.2% |
| Médio (100k) | Sequencial | 72.30 | 65.05 | 17.16 | 23.7% | 1383193 linhas/s | 1.00x | 100.0% |
| Médio (100k) | 1 thread(s) | 61.54 | 56.82 | 9.74 | 15.8% | 1624988 linhas/s | 1.17x | 117.5% |
| Médio (100k) | 2 thread(s) | 44.07 | 43.17 | 7.74 | 17.6% | 2269048 linhas/s | 1.64x | 82.0% |
| Médio (100k) | 4 thread(s) | 35.29 | 33.80 | 4.35 | 12.3% | 2833791 linhas/s | 2.05x | 51.2% |
| Médio (100k) | 8 thread(s) | 31.81 | 29.40 | 5.76 | 18.1% | 3143756 linhas/s | 2.27x | 28.4% |
| Grande (1M) | Sequencial | 692.18 | 693.99 | 57.13 | 8.3% | 1444717 linhas/s | 1.00x | 100.0% |
| Grande (1M) | 1 thread(s) | 749.44 | 766.03 | 67.85 | 9.1% | 1334338 linhas/s | 0.92x | 92.4% |
| Grande (1M) | 2 thread(s) | 586.90 | 597.01 | 73.00 | 12.4% | 1703872 linhas/s | 1.18x | 59.0% |
| Grande (1M) | 4 thread(s) | 514.57 | 554.87 | 90.47 | 17.6% | 1943387 linhas/s | 1.35x | 33.6% |
| Grande (1M) | 8 thread(s) | 494.83 | 503.34 | 84.88 | 17.2% | 2020885 linhas/s | 1.40x | 17.5% |

## Etapa 3 — Repositório Concorrente: Sequencial vs. Locks vs. Atores (70% Leitura / 20% Escrita / 10% Remoção)

| Cenário / Volume | Execução | Média (ms) | Mediana (ms) | Desvio Padrão (ms) | CV (%) | Vazão | Speedup | Eficiência |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 100k ops (Base 100k) | Sequencial | 10.37 | 9.21 | 1.91 | 18.4% | 9639539 ops/s | 1.00x | 100.0% |
| 100k ops (Base 100k) | Locks (1t) | 15.26 | 14.39 | 1.84 | 12.0% | 6551311 ops/s | 0.68x | 68.0% |
| 100k ops (Base 100k) | Locks (2t) | 36.31 | 34.30 | 9.63 | 26.5% | 2753797 ops/s | 0.29x | 14.3% |
| 100k ops (Base 100k) | Locks (4t) | 35.19 | 35.12 | 1.80 | 5.1% | 2841778 ops/s | 0.29x | 7.4% |
| 100k ops (Base 100k) | Locks (8t) | 43.26 | 43.08 | 1.97 | 4.6% | 2311475 ops/s | 0.24x | 3.0% |
| 100k ops (Base 100k) | Atores (1t) | 814.57 | 826.30 | 28.52 | 3.5% | 122764 ops/s | 0.01x | 1.3% |
| 100k ops (Base 100k) | Atores (2t) | 428.82 | 435.52 | 47.72 | 11.1% | 233196 ops/s | 0.02x | 1.2% |
| 100k ops (Base 100k) | Atores (4t) | 430.70 | 428.40 | 29.48 | 6.8% | 232182 ops/s | 0.02x | 0.6% |
| 100k ops (Base 100k) | Atores (8t) | 425.99 | 424.22 | 28.33 | 6.7% | 234745 ops/s | 0.02x | 0.3% |
| 500k ops (Base 100k) | Sequencial | 45.50 | 45.19 | 3.96 | 8.7% | 10988562 ops/s | 1.00x | 100.0% |
| 500k ops (Base 100k) | Locks (1t) | 60.32 | 51.91 | 21.55 | 35.7% | 8289257 ops/s | 0.75x | 75.4% |
| 500k ops (Base 100k) | Locks (2t) | 171.09 | 173.13 | 19.65 | 11.5% | 2922446 ops/s | 0.27x | 13.3% |
| 500k ops (Base 100k) | Locks (4t) | 221.28 | 220.16 | 14.28 | 6.5% | 2259615 ops/s | 0.21x | 5.1% |
| 500k ops (Base 100k) | Locks (8t) | 253.46 | 258.07 | 22.31 | 8.8% | 1972701 ops/s | 0.18x | 2.2% |
| 500k ops (Base 100k) | Atores (1t) | 3955.60 | 3969.38 | 105.05 | 2.7% | 126403 ops/s | 0.01x | 1.2% |
| 500k ops (Base 100k) | Atores (2t) | 2149.12 | 2111.76 | 108.07 | 5.0% | 232653 ops/s | 0.02x | 1.1% |
| 500k ops (Base 100k) | Atores (4t) | 1974.16 | 1965.20 | 40.52 | 2.1% | 253273 ops/s | 0.02x | 0.6% |
| 500k ops (Base 100k) | Atores (8t) | 2165.71 | 2025.36 | 268.54 | 12.4% | 230871 ops/s | 0.02x | 0.3% |

## Resumo Executivo dos Resultados

- **Etapa 1 (Geração):** Maior speedup de **1.69x** em `Grande (1M)` com `8 thread(s)` (vazão de **9459607 linhas/s**, mediana de 104.51 ms).
- **Etapa 2 (Leitura):** Maior speedup de **2.27x** em `Médio (100k)` com `8 thread(s)` (vazão de **3143756 linhas/s**, mediana de 29.40 ms).
- **Etapa 3 (Repositório):** Maior vazão de **10988562 ops/s** em `500k ops (Base 100k)` com `Sequencial` (speedup de **1.00x**, mediana de 45.19 ms).
