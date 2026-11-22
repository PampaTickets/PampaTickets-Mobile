package br.com.pampatickets.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val PampaJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = false
    coerceInputValues = true
}

@Serializable
enum class PerfilUsuario {
    PARTICIPANTE,
    ORGANIZADOR,
}

@Serializable
enum class StatusEvento {
    RASCUNHO,
    PUBLICADO,
    ENCERRADO,
    CANCELADO,
}

@Serializable
enum class TipoLote {
    INTEIRA,
    MEIA,
    PROMOCIONAL,
}

@Serializable
enum class MetodoPagamento {
    PIX,
    CREDIT_CARD,
    BOLETO,
}

@Serializable
enum class StatusPagamento {
    AGUARDANDO,
    APROVADO,
    CANCELADO,
    RECUSADO,
    ESTORNADO,
}

@Serializable
enum class StatusPedido {
    PENDENTE,
    PAGO,
    CANCELADO,
    REEMBOLSADO,
}

@Serializable
enum class StatusIngresso {
    ATIVO,
    UTILIZADO,
    CANCELADO,
}

@Serializable
enum class TipoDesconto {
    PERCENTUAL,
    VALOR_FIXO,
}

@Serializable
data class UsuarioResponse(
    val id: String,
    val nome: String,
    val email: String,
    @SerialName("cpf_cnpj") val cpfCnpj: String,
    val celular: String,
    val perfil: PerfilUsuario,
    val ativo: Boolean,
    @SerialName("criado_em") val criadoEm: String,
)

@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String = "bearer",
    val usuario: UsuarioResponse,
)

@Serializable
data class LoginRequest(val email: String, val senha: String)

@Serializable
data class CadastroRequest(
    val nome: String,
    val email: String,
    @SerialName("cpf_cnpj") val cpfCnpj: String,
    val celular: String,
    val senha: String,
    val perfil: PerfilUsuario,
)

@Serializable
data class MensagemResponse(val mensagem: String)

@Serializable
data class ConfirmarEmailRequest(val email: String, val codigo: String)

@Serializable
data class ReenviarConfirmacaoRequest(val email: String)

@Serializable
data class RecuperacaoSenhaRequest(val email: String)

@Serializable
data class RecuperacaoSenhaResponse(val mensagem: String)

@Serializable
data class ValidarCodigoRecuperacaoRequest(val email: String, val codigo: String)

@Serializable
data class CodigoValidadoResponse(val token: String, val mensagem: String)

@Serializable
data class RedefinirSenhaRequest(
    val email: String,
    val token: String,
    @SerialName("nova_senha") val novaSenha: String,
)

@Serializable
data class EventoResponse(
    val id: String,
    @SerialName("organizador_id") val organizadorId: String,
    val nome: String,
    val descricao: String? = null,
    @SerialName("data_inicio") val dataInicio: String,
    @SerialName("data_fim") val dataFim: String,
    val local: String,
    @SerialName("endereco_completo") val enderecoCompleto: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val status: StatusEvento,
    @SerialName("criado_em") val criadoEm: String,
    val categoria: String? = null,
    @SerialName("imagem_url") val imagemUrl: String? = null,
    @SerialName("preco_minimo") val precoMinimo: Double? = null,
)

@Serializable
data class LoteResponse(
    val id: String,
    @SerialName("evento_id") val eventoId: String,
    val nome: String,
    val tipo: TipoLote,
    val preco: Double,
    @SerialName("quantidade_total") val quantidadeTotal: Int,
    @SerialName("quantidade_vendida") val quantidadeVendida: Int,
    @SerialName("data_inicio_venda") val dataInicioVenda: String,
    @SerialName("data_fim_venda") val dataFimVenda: String,
    val ativo: Boolean,
    @SerialName("criado_em") val criadoEm: String,
    @SerialName("quantidade_disponivel") val quantidadeDisponivel: Int,
)

@Serializable
data class CupomValidarRequest(
    val codigo: String,
    @SerialName("valor_base") val valorBase: Double,
)

@Serializable
data class CupomValidarResponse(
    @SerialName("cupom_id") val cupomId: String,
    val codigo: String,
    @SerialName("tipo_desconto") val tipoDesconto: TipoDesconto,
    @SerialName("valor_desconto_aplicado") val valorDescontoAplicado: Double,
    @SerialName("valor_final") val valorFinal: Double,
)

@Serializable
data class PedidoItemCreate(
    @SerialName("lote_id") val loteId: String,
    val quantidade: Int,
)

@Serializable
data class PedidoCreate(
    @SerialName("evento_id") val eventoId: String,
    val itens: List<PedidoItemCreate>,
    val metodo: MetodoPagamento,
    @SerialName("cupom_codigo") val cupomCodigo: String? = null,
)

@Serializable
data class PedidoItemResponse(
    val id: String,
    @SerialName("pedido_id") val pedidoId: String,
    @SerialName("lote_id") val loteId: String,
    val quantidade: Int,
    @SerialName("preco_unitario") val precoUnitario: Double,
)

@Serializable
data class PedidoResponse(
    val id: String,
    @SerialName("participante_id") val participanteId: String,
    @SerialName("evento_id") val eventoId: String,
    @SerialName("valor_total") val valorTotal: Double,
    @SerialName("valor_desconto") val valorDesconto: Double,
    val status: StatusPedido,
    @SerialName("criado_em") val criadoEm: String,
    val itens: List<PedidoItemResponse> = emptyList(),
)

@Serializable
data class PixQrCode(
    val encodedImage: String,
    val payload: String,
    val expirationDate: String? = null,
)

@Serializable
data class Boleto(
    val bankSlipUrl: String? = null,
    val identificationField: String? = null,
    val barCode: String? = null,
)

@Serializable
data class PedidoCriadoResponse(
    val pedido: PedidoResponse,
    @SerialName("invoice_url") val invoiceUrl: String,
    @SerialName("charge_id") val chargeId: String,
    @SerialName("pix_qrcode") val pixQrcode: PixQrCode? = null,
    val boleto: Boleto? = null,
)

@Serializable
data class PagamentoStatusResponse(
    @SerialName("pedido_id") val pedidoId: String,
    val metodo: MetodoPagamento,
    @SerialName("status_pagamento") val statusPagamento: StatusPagamento,
    @SerialName("status_pedido") val statusPedido: StatusPedido,
    @SerialName("charge_id") val chargeId: String? = null,
    @SerialName("invoice_url") val invoiceUrl: String? = null,
    @SerialName("pix_qrcode") val pixQrcode: PixQrCode? = null,
    val boleto: Boleto? = null,
)

@Serializable
data class ReembolsoCreate(val motivo: String? = null)

@Serializable
data class ReembolsoResponse(
    val id: String,
    @SerialName("pagamento_id") val pagamentoId: String,
    val motivo: String? = null,
    @SerialName("valor_reembolsado") val valorReembolsado: Double,
    @SerialName("processado_em") val processadoEm: String? = null,
)

@Serializable
data class IngressoResponse(
    val id: String,
    @SerialName("qr_code_hash") val qrCodeHash: String,
    val status: StatusIngresso,
    @SerialName("pdf_url") val pdfUrl: String? = null,
    @SerialName("certificado_url") val certificadoUrl: String? = null,
    @SerialName("emitido_em") val emitidoEm: String,
    @SerialName("evento_nome") val eventoNome: String,
    @SerialName("evento_data_inicio") val eventoDataInicio: String,
    @SerialName("evento_local") val eventoLocal: String,
    @SerialName("lote_nome") val loteNome: String,
    @SerialName("pedido_id") val pedidoId: String? = null,
    @SerialName("reembolso_solicitado") val reembolsoSolicitado: Boolean = false,
)

@Serializable
data class CheckinRequest(
    @SerialName("qr_code_hash") val qrCodeHash: String,
)

@Serializable
data class CheckinResponse(
    @SerialName("checkin_id") val checkinId: String,
    @SerialName("ingresso_id") val ingressoId: String,
    @SerialName("realizado_em") val realizadoEm: String,
    @SerialName("evento_nome") val eventoNome: String,
    @SerialName("participante_nome") val participanteNome: String,
    @SerialName("certificado_url") val certificadoUrl: String? = null,
)

@Serializable
data class LoteResumo(
    val nome: String,
    val tipo: String,
    @SerialName("preco_unitario") val precoUnitario: Double,
    val vendidos: Int,
    val cortesias: Int,
    val checkins: Int,
    val receita: Double,
)

@Serializable
data class RelatorioResumoResponse(
    @SerialName("evento_nome") val eventoNome: String,
    @SerialName("receita_bruta") val receitaBruta: Double,
    @SerialName("desconto_cupons") val descontoCupons: Double,
    @SerialName("valor_reembolsado") val valorReembolsado: Double,
    @SerialName("receita_liquida") val receitaLiquida: Double,
    @SerialName("total_ingressos") val totalIngressos: Int,
    @SerialName("total_checkins") val totalCheckins: Int,
    @SerialName("taxa_comparecimento") val taxaComparecimento: Double,
    val lotes: List<LoteResumo> = emptyList(),
)

// Uma foto publicada num evento. As duas URLs são assinadas pelo backend
// (o armazenamento é privado) e hoje apontam para o mesmo arquivo.
@Serializable
data class FotoResponse(
    val id: String,
    @SerialName("evento_id") val eventoId: String,
    @SerialName("url_thumbnail") val urlMiniatura: String,
    @SerialName("url_original") val urlOriginal: String,
    @SerialName("publicado_em") val publicadoEm: String,
)

// Criar e editar evento pelo app (tarefa I5). O mesmo corpo serve para criar
// (POST) e para editar (PUT): na edição o backend aceita todos os campos.
// As datas vão em UTC no formato ISO (ex.: "2026-12-31T23:00:00Z").
@Serializable
data class EventoFormularioRequest(
    val nome: String,
    val descricao: String,
    @SerialName("data_inicio") val dataInicio: String,
    @SerialName("data_fim") val dataFim: String,
    val local: String,
    @SerialName("endereco_completo") val enderecoCompleto: String? = null,
    // Coordenadas do local, vindas da busca de endereço (tarefa I7).
    val latitude: Double? = null,
    val longitude: Double? = null,
)

// Novo lote de ingressos de um evento (tarefa I5). O mesmo corpo serve para
// editar (PUT api/lotes/{id}), porque o backend aceita os mesmos campos (I9).
@Serializable
data class LoteCreate(
    val nome: String,
    val tipo: TipoLote,
    val preco: Double,
    @SerialName("quantidade_total") val quantidadeTotal: Int,
    @SerialName("data_inicio_venda") val dataInicioVenda: String,
    @SerialName("data_fim_venda") val dataFimVenda: String,
)

// ---------- Cupons de desconto do evento (tarefa I9) ----------

@Serializable
data class CupomResponse(
    val id: String,
    @SerialName("evento_id") val eventoId: String,
    val codigo: String,
    @SerialName("tipo_desconto") val tipoDesconto: TipoDesconto,
    @SerialName("valor_desconto") val valorDesconto: Double,
    // Nulo quando o cupom não tem limite de usos.
    @SerialName("quantidade_maxima") val quantidadeMaxima: Int? = null,
    @SerialName("quantidade_usada") val quantidadeUsada: Int,
    @SerialName("valido_ate") val validoAte: String,
    val ativo: Boolean,
    @SerialName("criado_em") val criadoEm: String,
)

@Serializable
data class CupomCreate(
    val codigo: String,
    @SerialName("tipo_desconto") val tipoDesconto: TipoDesconto,
    @SerialName("valor_desconto") val valorDesconto: Double,
    @SerialName("quantidade_maxima") val quantidadeMaxima: Int? = null,
    @SerialName("valido_ate") val validoAte: String,
    val ativo: Boolean = true,
)

// Na edição, o código do cupom não muda (o backend não aceita). Campos nulos
// não são enviados, então dá para mandar só `ativo` para ligar ou desligar.
@Serializable
data class CupomUpdate(
    @SerialName("tipo_desconto") val tipoDesconto: TipoDesconto? = null,
    @SerialName("valor_desconto") val valorDesconto: Double? = null,
    @SerialName("quantidade_maxima") val quantidadeMaxima: Int? = null,
    @SerialName("valido_ate") val validoAte: String? = null,
    val ativo: Boolean? = null,
)

// ---------- Cortesias: ingressos grátis emitidos pelo organizador (tarefa I9) ----------

@Serializable
data class CortesiaCreate(
    @SerialName("lote_id") val loteId: String,
    @SerialName("email_beneficiado") val emailBeneficiado: String,
    val motivo: String? = null,
)

@Serializable
data class CortesiaResponse(
    val id: String,
    @SerialName("lote_id") val loteId: String,
    @SerialName("ingresso_id") val ingressoId: String? = null,
    @SerialName("emitida_em") val emitidaEm: String,
    @SerialName("beneficiado_email") val beneficiadoEmail: String,
    @SerialName("beneficiado_nome") val beneficiadoNome: String,
    @SerialName("lote_nome") val loteNome: String,
)

// ---------- Participantes: ingressos de um evento, vistos pelo organizador (tarefa I9) ----------

@Serializable
data class IngressoOrganizadorResponse(
    val id: String,
    @SerialName("qr_code_hash") val qrCodeHash: String,
    val status: StatusIngresso,
    @SerialName("emitido_em") val emitidoEm: String,
    @SerialName("lote_nome") val loteNome: String,
    @SerialName("participante_nome") val participanteNome: String,
    @SerialName("participante_email") val participanteEmail: String,
)
