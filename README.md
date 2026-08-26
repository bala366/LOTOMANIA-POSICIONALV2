# Lotomania Posicional V2

Projeto Android independente para estudo de tendência da Lotomania.

## Regras do motor
- 00 é tratado internamente como 100.
- Estudo posicional P01 a P20 sobre o histórico inteiro.
- Matriz de Pareto com múltiplos critérios.
- Arrasto / engrossando o talo sem resetar o histórico.
- Peso adicional dos dois últimos ciclos completos.
- Tendência 1: 20 dezenas.
- Tendência 2: 20 dezenas sem repetir a Tendência 1.
- Tendência de repetição: 10 dezenas do último resultado.
- O motor reserva espaço para que o conjunto final tenha 50 dezenas únicas.
- A união final pode conter as 20 dezenas do último resultado; isso não é penalizado.

## PDF
O volante completo 01 a 99 + 00 é gerado em PDF:
- Laranja: dezenas do jogo final de 50.
- Vermelho: falhas.

## GitHub Actions
Workflow pronto em `.github/workflows/build-apk.yml`.
Abra Actions > Compilar APK Lotomania Posicional V2 > Run workflow.
