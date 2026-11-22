package br.com.pampatickets.ui.theme

import androidx.compose.ui.graphics.Color

// Cores do app, copiadas dos tokens do site (PampaTickets-Frontend/src/index.css).
// Regra do visual: "a plataforma é noite, a foto é luz". A interface usa verdes
// profundos e cinzas puxados para o verde; a cor forte fica para o verde da
// marca e para o dourado, usado com moderação.
// O comentário ao lado de cada cor é o nome do token no site.

// ---------- Tema escuro (padrão) ----------
val EscuroFundo = Color(0xFF070D0A) // --pt-bg
val EscuroNoite = Color(0xFF050A08) // --pt-night
val EscuroSuperficie = Color(0xFF0B130F) // --pt-surface
val EscuroCartao = Color(0xFF0F1813) // --pt-bg-card
val EscuroCartaoDestaque = Color(0xFF172219) // --pt-bg-card-2
val EscuroBorda = Color(0xFF223027) // --pt-border
val EscuroTexto = Color(0xFFEEF4EF) // --pt-text
val EscuroTextoSecundario = Color(0xFFA5B5AA) // --pt-text-dim
val EscuroVerde = Color(0xFF61B600) // --pt-accent (verde vivo da logo)
val EscuroTextoSobreVerde = Color(0xFF0B0F0E) // --pt-accent-on
val EscuroVerdeSuave = Color(0xFF234500) // --pt-brand-900
val EscuroTextoSobreVerdeSuave = Color(0xFFE3F6C4) // --pt-brand-100
val EscuroTextoVerde = Color(0xFFA6E04A) // --pt-accent-text (verde para texto)
val EscuroFundoVerdeTransparente = Color(0x2672C206) // --pt-accent-soft
val EscuroDourado = Color(0xFFF6C443) // --pt-sun
val EscuroErro = Color(0xFFFB7185) // --pt-danger
val EscuroFundoErro = Color(0xFF3B1219)
val EscuroTextoErro = Color(0xFFFECDD3) // --pt-danger-text-strong
val EscuroSucesso = Color(0xFF86EFAC) // --pt-success

// ---------- Tema claro ----------
val ClaroFundo = Color(0xFFF4F6F0) // --pt-bg (papel esverdeado, sem branco puro)
val ClaroSuperficie = Color(0xFFEBEEE5) // --pt-surface
val ClaroCartao = Color(0xFFFCFDF9) // --pt-bg-card
val ClaroCartaoDestaque = Color(0xFFE2E6DA) // --pt-bg-card-2
val ClaroBorda = Color(0xFFD5DBCC) // --pt-border
val ClaroTexto = Color(0xFF0E1410) // --pt-text
val ClaroTextoSecundario = Color(0xFF46524A) // --pt-text-dim
val ClaroVerde = Color(0xFF0D5C4C) // --pt-accent (verde-petróleo)
val ClaroTextoSobreVerde = Color(0xFFFFFFFF) // --pt-accent-on
val ClaroVerdeSuave = Color(0xFFECF6F3) // --pt-brand-50
val ClaroTextoSobreVerdeSuave = Color(0xFF062C25) // --pt-brand-900
val ClaroTextoVerde = Color(0xFF0A4A3D) // --pt-accent-text
val ClaroDourado = Color(0xFF8A5A00) // --pt-sun (versão escura, legível como texto)
val ClaroErro = Color(0xFFBE123C) // --pt-danger
val ClaroFundoErro = Color(0xFFFFF1F2) // --pt-danger-bg
val ClaroTextoErro = Color(0xFF9F1239) // --pt-danger-text-strong
val ClaroSucesso = Color(0xFF15803D) // --pt-success

// ---------- Scanner (resultado do check-in, igual nos dois temas) ----------
// Telas de resultado do check-in: verde para ingresso aceito, vermelho para recusado.
val ScannerFundoAceito = Color(0xFF234500)
val ScannerFundoRecusado = Color(0xFF4C0519)

// QR Code: contraste máximo (fundo branco, código quase preto) para ler na portaria.
val QrFundo = Color(0xFFFFFFFF)
val QrCodigo = Color(0xFF0C140A)
