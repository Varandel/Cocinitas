package com.example.cocinitas.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class TipoComida {
    @SerialName("Comida") Comida,
    @SerialName("Cena") Cena
}

enum class UnidadTiempo(val abreviatura: String) {
    @SerialName("mins") MINUTOS("mins"),
    @SerialName("secs") SEGUNDOS("secs"),
    @SerialName("hs") HORAS("hs")
}

@Serializable
data class DuracionReceta(
    @SerialName("Valor") val valor: Double? = null,
    @SerialName("Unidad") val unidad: UnidadTiempo? = null
)

@Serializable
data class MedidaIngrediente(
    @SerialName("Volumen (en mL)") val volumenMl: Double? = null,
    @SerialName("Masa (en gramos)") val masaGramos: Double? = null,
    @SerialName("Cantidad") val cantidad: Int? = null,
    @SerialName("Otro") val textoLibre: String? = null
)

@Serializable
data class Ingrediente(
    @SerialName("Nombre") val nombre: String,
    @SerialName("Medidas") val medidas: MedidaIngrediente
)

@Serializable
data class Receta(
    @SerialName("Nombre") val nombre: String,
    @SerialName("Tipo Alimentos") val tipoAlimentos: List<String>,
    @SerialName("Pasos Receta") val pasosReceta: List<String>,
    @SerialName("Ingredientes") val ingredientes: List<Ingrediente>,
    @SerialName("Tipos Comida") val tiposComida: List<TipoComida>,
    @SerialName("Duración") val duracion: DuracionReceta? = null
)

enum class UnidadMedida(val label: String) {
    VOLUMEN("Volumen (en mL)"),
    MASA("Masa (en gramos)"),
    CANTIDAD("Cantidad"),
    OTRO("Otro")
}

fun formatearMedida(ingrediente: Ingrediente): String {
    val m = ingrediente.medidas
    return when {
        m.volumenMl != null -> "${m.volumenMl} mL"
        m.masaGramos != null -> "${m.masaGramos} g"
        m.cantidad != null -> "${m.cantidad} uds"
        m.textoLibre != null -> m.textoLibre
        else -> "Al gusto"
    }
}

fun formatearDuracion(duracion: DuracionReceta?): String {
    if (duracion == null || duracion.valor == null || duracion.unidad == null) return "No especificada"
    val valFormateado = if (duracion.valor % 1.0 == 0.0) duracion.valor.toInt().toString() else duracion.valor.toString()
    return "$valFormateado ${duracion.unidad.abreviatura}"
}