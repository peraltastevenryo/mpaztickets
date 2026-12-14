package com.example.mpaztickets

import com.example.mpaztickets.data.Ticket
import com.example.mpaztickets.data.TicketRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketRepositoryTest {

    private fun crearTicket(id: Int, solicitante: String = "Ana Soto") = Ticket(
        id = id,
        titulo = "Proyector no enciende",
        descripcion = "El proyector de la sala no enciende",
        categoria = "Tecnología",
        ubicacion = "Sala de clases",
        solicitante = solicitante
    )

    @Test
    fun refrescarCargaLosTickets() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1))
        val repository = TicketRepository(fake)

        repository.refrescar()

        assertEquals(1, repository.todosLosTickets.first().size)
    }

    @Test
    fun insertarTicketLoGuardaEnElServidor() = runBlocking {
        val fake = FakeTicketApi()
        val repository = TicketRepository(fake)

        repository.insertarTicket(crearTicket(0))

        assertEquals(1, fake.tickets.size)
    }

    @Test
    fun actualizarTicketCambiaElEstado() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1))
        val repository = TicketRepository(fake)

        repository.actualizarTicket(crearTicket(1).copy(estado = "En Proceso"))

        assertEquals("En Proceso", fake.tickets[0].estado)
    }

    @Test
    fun obtenerTicketPorIdDevuelveElTicket() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1))
        val repository = TicketRepository(fake)

        assertEquals(1, repository.obtenerTicketPorId(1)?.id)
    }

    @Test
    fun eliminarTicketExistenteDevuelveTrue() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1))
        val repository = TicketRepository(fake)

        assertTrue(repository.eliminarTicket(1))
        assertTrue(fake.tickets.isEmpty())
    }

    @Test
    fun obtenerTicketsPorSolicitanteFiltraSoloSusTickets() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1, solicitante = "Ana Soto"))
        fake.tickets.add(crearTicket(2, solicitante = "Luis Pérez"))
        val repository = TicketRepository(fake)
        repository.refrescar()

        val resultado = repository.obtenerTicketsPorSolicitante("Ana Soto").first()

        assertEquals(1, resultado.size)
    }

    @Test
    fun obtenerTicketsPorPrioridadOrdenaDeAltaABaja() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1).copy(prioridad = "Baja"))
        fake.tickets.add(crearTicket(2).copy(prioridad = "Alta"))
        val repository = TicketRepository(fake)
        repository.refrescar()

        val resultado = repository.obtenerTicketsPorPrioridad().first()

        assertEquals("Alta", resultado[0].prioridad)
    }

    @Test
    fun obtenerTicketsPorResponsableFiltraPorResponsable() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1).copy(responsable = "Pedro Rojas"))
        fake.tickets.add(crearTicket(2).copy(responsable = "Otro"))
        val repository = TicketRepository(fake)
        repository.refrescar()

        val resultado = repository.obtenerTicketsPorResponsable("Pedro Rojas").first()

        assertEquals(1, resultado.size)
    }

    @Test
    fun obtenerTicketsPorResponsableYPrioridadOrdena() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1).copy(responsable = "Pedro Rojas", prioridad = "Baja"))
        fake.tickets.add(crearTicket(2).copy(responsable = "Pedro Rojas", prioridad = "Alta"))
        val repository = TicketRepository(fake)
        repository.refrescar()

        val resultado = repository.obtenerTicketsPorResponsableYPrioridad("Pedro Rojas").first()

        assertEquals("Alta", resultado[0].prioridad)
    }

    @Test
    fun eliminarTicketInexistenteDevuelveFalse() = runBlocking {
        val repository = TicketRepository(FakeTicketApi())

        assertFalse(repository.eliminarTicket(99))
    }

    @Test
    fun obtenerTicketsPorSolicitanteSinCoincidenciasDevuelveListaVacia() = runBlocking {
        val fake = FakeTicketApi()
        fake.tickets.add(crearTicket(1, solicitante = "Ana Soto"))
        val repository = TicketRepository(fake)
        repository.refrescar()

        val resultado = repository.obtenerTicketsPorSolicitante("Nadie").first()

        assertTrue(resultado.isEmpty())
    }

    @Test
    fun insertarTicketSinConexionNoGuardaNada() = runBlocking {
        val fake = FakeTicketApi().apply { fallar = true }
        val repository = TicketRepository(fake)

        repository.insertarTicket(crearTicket(0))

        assertTrue(fake.tickets.isEmpty())
    }
}