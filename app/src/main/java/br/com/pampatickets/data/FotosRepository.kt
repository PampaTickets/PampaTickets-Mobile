package br.com.pampatickets.data

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import android.content.Context
import android.net.Uri
import br.com.pampatickets.domain.problemaNaFoto
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Acesso às fotos de um evento: listar (participante e organizador),
 * enviar e excluir (só o organizador dono do evento).
 *
 * As telas usam este repositório e não falam direto com a API.
 */
class FotosRepository(
    private val api: PampaApi,
    private val context: Context,
) {
    /** Fotos publicadas no evento. Exige login. */
    suspend fun listar(eventoId: String): List<FotoResponse> = ioApi { api.listarFotos(eventoId) }

    /**
     * Envia as fotos escolhidas no aparelho, todas de uma vez.
     *
     * Antes de enviar, confere o tipo e o tamanho de cada foto. Se alguma não
     * servir, nada é enviado e a mensagem do problema chega à tela como erro.
     */
    suspend fun enviar(eventoId: String, fotosEscolhidas: List<Uri>): List<FotoResponse> {
        // Ler os arquivos (até 10 MB cada) fora da thread principal,
        // senão a tela trava enquanto as fotos são lidas.
        val partesDoEnvio = withContext(Dispatchers.IO) {
            fotosEscolhidas.mapIndexed { posicao, endereco ->
                montarParteDoEnvio(endereco, posicao)
            }
        }
        return ioApi { api.enviarFotos(eventoId, partesDoEnvio) }
    }

    /** Remove uma foto do evento. */
    suspend fun excluir(fotoId: String) {
        ioApi { api.excluirFoto(fotoId) }
    }

    // Lê a foto do aparelho e transforma numa parte do envio multipart.
    private fun montarParteDoEnvio(endereco: Uri, posicao: Int): MultipartBody.Part {
        val leitorDeArquivos = context.contentResolver
        val tipoDoArquivo = leitorDeArquivos.getType(endereco)
        val conteudo = try {
            leitorDeArquivos.openInputStream(endereco)?.use { it.readBytes() }
        } catch (_: IOException) {
            // Ex.: a foto estava na nuvem e não baixou, ou foi apagada.
            null
        } ?: throw ApiException(0, texto(R.string.erro_ler_foto))

        val problema = problemaNaFoto(tipoDoArquivo, conteudo.size.toLong())
        if (problema != null) {
            throw ApiException(0, problema)
        }

        // O nome do arquivo não importa para o backend (ele gera um novo),
        // mas o multipart exige um.
        val nomeDoArquivo = "foto-${posicao + 1}"
        val corpo = conteudo.toRequestBody(tipoDoArquivo!!.toMediaType())
        return MultipartBody.Part.createFormData("files", nomeDoArquivo, corpo)
    }
}
