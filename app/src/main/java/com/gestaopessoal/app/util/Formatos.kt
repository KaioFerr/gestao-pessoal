package com.gestaopessoal.app.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PT_BR: Locale = Locale.forLanguageTag("pt-BR")
private val FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy", PT_BR)
private val FORMATO_MES = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PT_BR)

fun formatarMoeda(centavos: Long): String =
    NumberFormat.getCurrencyInstance(PT_BR).format(BigDecimal.valueOf(centavos, 2))

fun formatarData(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(FORMATO_DATA)

fun formatarMes(mes: YearMonth): String =
    mes.format(FORMATO_MES).replaceFirstChar { it.titlecase(PT_BR) }

/** Centavos -> texto editável, ex.: 123456 -> "1234,56". */
fun centavosParaTexto(centavos: Long): String =
    BigDecimal.valueOf(centavos, 2).toPlainString().replace('.', ',')

/**
 * Converte o texto digitado em centavos. Aceita "1234,56", "1.234,56", "1234.56" e "R$ 10".
 * Retorna null se o texto for inválido ou negativo.
 */
fun textoParaCentavos(texto: String): Long? {
    var limpo = texto.replace("R$", "").replace(" ", "").trim().replace(" ", "")
    if (limpo.isEmpty()) return null
    limpo = if (limpo.contains(',')) {
        limpo.replace(".", "").replace(',', '.')
    } else if (limpo.count { it == '.' } > 1) {
        limpo.replace(".", "")
    } else {
        limpo
    }
    val valor = limpo.toBigDecimalOrNull() ?: return null
    if (valor.signum() < 0) return null
    return valor.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
}
