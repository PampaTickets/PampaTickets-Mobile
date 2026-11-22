package br.com.pampatickets

import br.com.pampatickets.ui.participante.AcaoSessao
import br.com.pampatickets.ui.participante.OrigemLogin
import br.com.pampatickets.ui.participante.acaoAoMudarSessao
import br.com.pampatickets.ui.participante.deveDescartarDestino
import br.com.pampatickets.ui.participante.ehRotaDeAutenticacao
import br.com.pampatickets.ui.participante.exigeLogin
import br.com.pampatickets.ui.participante.origemDaRota
import br.com.pampatickets.ui.participante.origemDoPainel
import br.com.pampatickets.ui.participante.rotaDeEntrada
import br.com.pampatickets.ui.participante.rotaAposPerderSessao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JornadaLoginTest {
    @Test fun rotasProtegidasExigemLogin() {
        listOf("perfil", "ingressos", "checkout/{id}", "checkout/abc", "pagamento/{id}", "ingresso/{id}", "ingresso/9")
            .forEach { assertTrue(it, exigeLogin(it)) }
    }

    @Test fun rotasPublicasNaoExigemLogin() {
        listOf("inicio", "buscar", "evento/{id}", "evento/abc", "auth/login", "auth/cadastro", null)
            .forEach { assertFalse(it.toString(), exigeLogin(it)) }
    }

    @Test fun origemDoPainelPorDestino() {
        assertEquals(OrigemLogin.Compra, origemDoPainel("checkout/abc"))
        assertEquals(OrigemLogin.Ingressos, origemDoPainel("ingressos"))
        assertEquals(OrigemLogin.Conta, origemDoPainel("perfil"))
        assertEquals(OrigemLogin.Compra, origemDoPainel("pagamento/abc"))
        assertEquals(OrigemLogin.Ingressos, origemDoPainel("ingresso/9"))
        assertEquals(OrigemLogin.Fotos, origemDoPainel("fotos"))
        assertEquals(OrigemLogin.Conta, origemDoPainel("qualquer"))
    }

    @Test fun telaDeEntradaCarregaAOrigem() {
        assertEquals("auth/entrar/Compra", rotaDeEntrada("checkout/abc"))
        assertEquals("auth/entrar/Ingressos", rotaDeEntrada("ingressos"))
        assertEquals("auth/entrar/Conta", rotaDeEntrada("perfil"))
        assertEquals("auth/entrar/Fotos", rotaDeEntrada("fotos"))
        assertEquals(OrigemLogin.Fotos, origemDaRota("Fotos"))
        assertTrue(ehRotaDeAutenticacao(rotaDeEntrada("perfil")))
        assertEquals(OrigemLogin.Compra, origemDaRota("Compra"))
        assertEquals(OrigemLogin.Conta, origemDaRota(null))
        assertEquals(OrigemLogin.Conta, origemDaRota("invalida"))
    }

    @Test fun reconheceRotasDeAutenticacao() {
        assertTrue(ehRotaDeAutenticacao("auth/login"))
        assertTrue(ehRotaDeAutenticacao("auth/nova"))
        assertFalse(ehRotaDeAutenticacao("inicio"))
        assertFalse(ehRotaDeAutenticacao(null))
    }

    @Test fun perderSessaoEmRotaProtegidaVaiParaInicio() {
        assertEquals("inicio", rotaAposPerderSessao("checkout/{id}"))
        assertEquals("inicio", rotaAposPerderSessao("perfil"))
        assertNull(rotaAposPerderSessao("evento/{id}"))
        assertNull(rotaAposPerderSessao("inicio"))
        assertNull(rotaAposPerderSessao(null))
    }

    @Test fun descartaDestinoSoAoSairDaAutenticacaoSemLogar() {
        assertTrue(deveDescartarDestino("auth/login", "evento/{id}", logado = false))
        assertFalse(deveDescartarDestino("auth/login", "evento/{id}", logado = true))
        assertFalse(deveDescartarDestino("auth/login", "auth/cadastro", logado = false))
        assertFalse(deveDescartarDestino("evento/{id}", "auth/login", logado = false))
        assertFalse(deveDescartarDestino(null, "inicio", logado = false))
    }

    @Test fun loginLevaAoDestinoPendente() {
        assertEquals(AcaoSessao.SairDaAutenticacao("checkout/abc"), acaoAoMudarSessao(false, true, "auth/login", "checkout/abc"))
        assertEquals(AcaoSessao.SairDaAutenticacao(null), acaoAoMudarSessao(false, true, "auth/login", null))
    }

    @Test fun logoutEmRotaProtegidaVoltaParaInicio() {
        assertEquals(AcaoSessao.VoltarParaInicio, acaoAoMudarSessao(true, false, "ingressos", null))
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(true, false, "evento/{id}", null))
    }

    @Test fun semTransicaoNaoFazNada() {
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(true, true, "perfil", null))
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(false, false, "inicio", "perfil"))
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(false, true, "inicio", "perfil"))
    }
}
