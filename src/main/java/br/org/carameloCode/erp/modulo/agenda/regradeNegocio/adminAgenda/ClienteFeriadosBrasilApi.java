package br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda;

import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê os feriados nacionais de um ano na BrasilAPI
 * (https://brasilapi.com.br/api/feriados/v1/{ano}), gratuita e sem token. A
 * resposta é uma lista de objetos com date (AAAA-MM-DD), name e type.
 *
 * @author salvio
 */
public final class ClienteFeriadosBrasilApi {

    private static final String URL_FERIADOS = "https://brasilapi.com.br/api/feriados/v1/";
    private static final int TEMPO_LIMITE_MS = 15000;

    private ClienteFeriadosBrasilApi() {
    }

    public static class FeriadoNacional {

        private final LocalDate data;
        private final String nome;

        public FeriadoNacional(LocalDate pData, String pNome) {
            data = pData;
            nome = pNome;
        }

        public LocalDate getData() {
            return data;
        }

        public String getNome() {
            return nome;
        }
    }

    public static List<FeriadoNacional> getFeriadosNacionais(int pAno) throws ErroRegraDeNegocio {
        String resposta;
        HttpURLConnection conexao = null;
        try {
            conexao = (HttpURLConnection) new URL(URL_FERIADOS + pAno).openConnection();
            conexao.setRequestMethod("GET");
            conexao.setRequestProperty("Accept", "application/json");
            conexao.setConnectTimeout(TEMPO_LIMITE_MS);
            conexao.setReadTimeout(TEMPO_LIMITE_MS);
            int status = conexao.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new ErroRegraDeNegocio("A BrasilAPI respondeu " + status + " para os feriados de " + pAno);
            }
            try (InputStream entrada = conexao.getInputStream()) {
                resposta = lerTudo(entrada);
            }
        } catch (IOException ex) {
            throw new ErroRegraDeNegocio("Falha consultando os feriados de " + pAno + " na BrasilAPI: " + ex.getMessage());
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }

        List<FeriadoNacional> feriados = new ArrayList<>();
        JsonArray lista;
        try {
            lista = UtilCRCJson.getJsonArrayByTexto(resposta);
        } catch (Throwable t) {
            throw new ErroRegraDeNegocio("A BrasilAPI devolveu uma resposta inválida para os feriados de " + pAno);
        }
        for (JsonValue valor : lista) {
            if (valor.getValueType() != JsonValue.ValueType.OBJECT) {
                continue;
            }
            JsonObject item = valor.asJsonObject();
            try {
                LocalDate data = LocalDate.parse(item.getString("date", ""));
                String nome = item.getString("name", "Feriado nacional");
                feriados.add(new FeriadoNacional(data, nome));
            } catch (RuntimeException ex) {
                //item sem data válida: ignora e segue com os demais
            }
        }
        return feriados;
    }

    private static String lerTudo(InputStream pEntrada) throws IOException {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int lidos;
        while ((lidos = pEntrada.read(buffer)) != -1) {
            saida.write(buffer, 0, lidos);
        }
        return new String(saida.toByteArray(), StandardCharsets.UTF_8);
    }

}
