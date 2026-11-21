package br.com.pampatickets

import br.com.pampatickets.domain.PreferenciaDeTema
import br.com.pampatickets.domain.preferenciaDeTemaSalva
import br.com.pampatickets.domain.usarTemaEscuro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaTest {
    @Test fun semEscolhaSalvaOTemaEhEscuro() {
        assertEquals(PreferenciaDeTema.Escuro, preferenciaDeTemaSalva(null))
        assertEquals(PreferenciaDeTema.Escuro, preferenciaDeTemaSalva("qualquer"))
    }

    @Test fun leAEscolhaSalva() {
        assertEquals(PreferenciaDeTema.Claro, preferenciaDeTemaSalva("Claro"))
        assertEquals(PreferenciaDeTema.Sistema, preferenciaDeTemaSalva("Sistema"))
    }

    @Test fun escuroEClaroIgnoramOSistema() {
        assertTrue(usarTemaEscuro(PreferenciaDeTema.Escuro, sistemaEstaEscuro = false))
        assertFalse(usarTemaEscuro(PreferenciaDeTema.Claro, sistemaEstaEscuro = true))
    }

    @Test fun sistemaSegueOAndroid() {
        assertTrue(usarTemaEscuro(PreferenciaDeTema.Sistema, sistemaEstaEscuro = true))
        assertFalse(usarTemaEscuro(PreferenciaDeTema.Sistema, sistemaEstaEscuro = false))
    }
}
