package com.example.mpaztickets.data

import com.example.mpaztickets.data.remote.RetrofitInstance
import com.example.mpaztickets.data.remote.TicketApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class TicketRepository(
    private val api: TicketApi = RetrofitInstance.tickets
) {

    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())

    val todosLosTickets: Flow<List<Ticket>> =
        _tickets.map { lista -> lista.sortedByDescending { it.fechaCreacion } }

    private fun peso(prioridad: String) = when (prioridad) {
        "Alta" -> 1
        "Normal" -> 2
        "Baja" -> 3
        else -> 4
    }

    suspend fun refrescar() {
        try {
            _tickets.value = api.listar()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insertarTicket(ticket: Ticket): Boolean {
        return try {
            api.crear(ticket)
            refrescar()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun actualizarTicket(ticket: Ticket): Boolean {
        return try {
            api.actualizar(ticket.id, ticket)
            refrescar()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun obtenerTicketPorId(id: Int): Ticket? {
        return try {
            api.obtener(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    suspend fun eliminarTicket(id: Int): Boolean {
        return try {
            api.eliminar(id).isSuccessful
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }
    fun obtenerTicketsPorSolicitante(nombre: String): Flow<List<Ticket>> =
        todosLosTickets.map { lista -> lista.filter { it.solicitante == nombre } }

    fun obtenerTicketsPorResponsable(nombre: String): Flow<List<Ticket>> =
        todosLosTickets.map { lista -> lista.filter { it.responsable == nombre } }

    fun obtenerTicketsPorPrioridad(): Flow<List<Ticket>> =
        _tickets.map { lista -> lista.sortedBy { peso(it.prioridad) } }

    fun obtenerTicketsPorResponsableYPrioridad(nombreResponsable: String): Flow<List<Ticket>> =
        _tickets.map { lista ->
            lista.filter { it.responsable == nombreResponsable }.sortedBy { peso(it.prioridad) }
        }
}