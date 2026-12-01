# Gestão Pessoal

App Android (Kotlin + Jetpack Compose) para controlar contas pessoais organizadas por categorias.

## Funcionalidades

| Tela | O que faz |
|---|---|
| **Contas** | Lista as contas do mês, com navegação entre meses, filtro por categoria, totais (total / pago / pendente), marcação de paga com um toque e destaque para contas atrasadas |
| **Nova/Editar conta** | Descrição, valor (aceita `1.234,56` ou `1234.56`), categoria, vencimento (calendário), observação e status de pagamento |
| **Resumo** | Gastos do mês agrupados por categoria, com percentual, barra proporcional e valores pago/pendente |
| **Categorias** | Criar, renomear, trocar a cor e excluir categorias (só é possível excluir categorias sem contas) |

Na primeira execução o banco vem com as categorias: Moradia, Alimentação, Transporte, Saúde, Educação, Lazer, Assinaturas e Outros.

## Stack

- Kotlin 2.0 · Jetpack Compose (Material 3, cores dinâmicas no Android 12+)
- Room (SQLite local) com Flow
- ViewModel + StateFlow · Navigation Compose
- minSdk 26 · targetSdk 35

Os valores são armazenados em **centavos** (`Long`) para evitar erros de arredondamento.

## Estrutura

```
app/src/main/java/com/gestaopessoal/app/
├── GestaoApp.kt          # Application: cria o banco e o repositório
├── MainActivity.kt       # Navegação e barra inferior
├── data/                 # Entidades Room, DAOs, banco e repositório
├── ui/MainViewModel.kt   # Estado do app (mês, filtros, totais, resumo)
├── ui/screens/           # Telas Compose
├── ui/theme/             # Tema Material 3
└── util/Formatos.kt      # Formatação/conversão de moeda e datas (pt-BR)
```

## Como rodar

1. Abra a pasta do projeto no Android Studio (Ladybug ou mais recente).
2. Aguarde o sync do Gradle.
3. Rode em um emulador ou dispositivo (API 26+).

Testes unitários: `./gradlew test`
