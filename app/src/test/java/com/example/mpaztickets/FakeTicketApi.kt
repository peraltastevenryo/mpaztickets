package com.example.mpaztickets

import com.example.mpaztickets.data.Ticket
import com.example.mpaztickets.data.remote.AsignarRequest
import com.example.mpaztickets.data.remote.EstadoRequest
import com.example.mpaztickets.data.remote.TicketApi
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeTicketApi : TicketApi {

    val tickets = mutableListOf<Ticket>()

    override suspend fun crear(t: Ticket): Ticket {
        val nuevo = t.copy(id = tickets.size + 1)
        tickets.add(nuevo)
        return nuevo
    }

    override suspend fun listar(solicitante: String?, responsable: String?): List<Ticket> {
        return tickets.filter {
            (solicitante == null || it.solicitante == solicitante) &&
                    (responsable == null || it.responsable == responsable)
        }
    }

    override suspend fun obtener(id: Int): Ticket {
        return tickets.first { it.id == id }
    }

    override suspend fun actualizar(id: Int, t: Ticket): Ticket {
        val posicion = tickets.indexOfFirst { it.id == id }
        tickets[posicion] = t
        return t
    }

    override suspend fun asignar(id: Int, r: AsignarRequest): Ticket {
        val posicion = tickets.indexOfFirst { it.id == id }
        val asignado = tickets[posicion].copy(responsable = r.responsable, estado = "Asignado")
        tickets[posicion] = asignado
        return asignado
    }

    override suspend fun cambiarEstado(id: Int, r: EstadoRequest): Ticket {
        val posicion = tickets.indexOfFirst { it.id == id }
        val actualizado = tickets[posicion].copy(estado = r.estado)
        tickets[posicion] = actualizado
        return actualizado
    }

    override suspend fun eliminar(id: Int): Response<Unit> {
        return if (tickets.removeAll { it.id == id }) {
            Response.success(Unit)
        } else {
            Response.error(404, "".toResponseBody(null))
        }
    }
}