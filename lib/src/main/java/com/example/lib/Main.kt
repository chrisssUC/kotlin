package com.example.lib
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

open class Entrada(
    val id: Int,
    val precio: Int
) {

    open fun mostrarDetalle() {
        println("ID: $id")
        println("Precio: $precio")
    }
}



class EntradaGeneral(
    id: Int,
    precio: Int
) : Entrada(id, precio) {

    override fun mostrarDetalle() {
        println("Entrada General")
        println("ID: $id")
        println("Precio: $precio")
    }
}


class EntradaVIP(
    id: Int,
    precio: Int,
    val beneficio: String
) : Entrada(id, precio) {
    override fun mostrarDetalle() {
        println("Entrada VIP")
        println("ID: $id")
        println("Precio: $precio")
        println("Beneficio: $beneficio")
    }
}

sealed class EstadoValidacion {

    object Validando : EstadoValidacion()

    class Valida(
        val entrada: Entrada
    ) : EstadoValidacion()

    class NoValida(
        val mensaje: String
    ) : EstadoValidacion()
}

suspend fun validarEntrada(
    id: Int,
    entradas: List<Entrada>
): EstadoValidacion {

    delay(2000)

    for (entrada in entradas) {

        if (entrada.id == id) {
            return EstadoValidacion.Valida(entrada)
        }
    }

    return EstadoValidacion.NoValida(
        "Entrada no encontrada"
    )
}

fun main() {

    val entradas = listOf(
        EntradaGeneral(1, 10000),
        EntradaGeneral(2, 12000),
        EntradaVIP(3, 20000, "Acceso preferencial"),
        EntradaVIP(4, 25000, "Acceso backstage")
    )
    var total = 0

    for (entrada in entradas) {
        total = total + entrada.precio
    }

    println("Ingreso total: $total")
    val entradasVIP = entradas.filter { entrada ->
        entrada is EntradaVIP
    }

    println("Entradas VIP vendidas: ${entradasVIP.size}")

    runBlocking {

        println("Validando entrada...")

        val resultado = validarEntrada(3, entradas)

        when (resultado) {

            is EstadoValidacion.Valida -> {
                println("Entrada valida")
                resultado.entrada.mostrarDetalle()
            }

            is EstadoValidacion.NoValida -> {
                println("Entrada no valida")
                println(resultado.mensaje)
            }

            EstadoValidacion.Validando -> {
                println("Validando...")
            }
        }
    }
}