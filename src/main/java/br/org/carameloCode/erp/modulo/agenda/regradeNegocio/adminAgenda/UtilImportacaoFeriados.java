package br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.FolgaPessoal;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.ClienteFeriadosBrasilApi.FeriadoNacional;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Regra da importação dos feriados nacionais da BrasilAPI, sem a resposta da
 * ação, para ser usada pela ação manual do administrador da agenda e pela ação
 * automática do módulo de aplicação do CRM.
 *
 * Busca o ano atual e o seguinte, mas só os anos que ainda não têm feriado
 * importado: rodando todo mês, na prática chama a API uma vez por ano. Grava
 * sem recorrente, sem data final e com origem API, não insere num dia que já
 * cai num feriado geral (manual ou importado) e nunca altera nem apaga nada.
 *
 * @author salvio
 */
public final class UtilImportacaoFeriados {

    /**
     * Quem grava o feriado novo: normalmente o atualizarEntidade da resposta
     * da ação, para valer a transação dela.
     */
    public interface GravadorFeriado {

        Feriado gravar(Feriado pFeriado) throws ErroRegraDeNegocio;
    }

    private UtilImportacaoFeriados() {
    }

    /**
     * @param pExistentes todos os feriados e folgas da tabela; os novos são
     * acrescentados nela
     * @param pGravador grava cada feriado novo
     * @param pAvisos recebe o erro de um ano que falhou e o total importado
     * @return quantidade de feriados inseridos
     */
    public static int importarNacionais(List<Feriado> pExistentes, GravadorFeriado pGravador, List<String> pAvisos) throws ErroRegraDeNegocio {
        int anoAtual = LocalDate.now(ZoneId.of("America/Sao_Paulo")).getYear();
        int inseridos = 0;
        for (int ano = anoAtual; ano <= anoAtual + 1; ano++) {
            if (isAnoJaImportado(pExistentes, ano)) {
                continue;
            }
            List<FeriadoNacional> nacionais;
            try {
                nacionais = ClienteFeriadosBrasilApi.getFeriadosNacionais(ano);
            } catch (ErroRegraDeNegocio ex) {
                //um ano que falha não impede o outro; tenta de novo na próxima execução
                pAvisos.add(ex.getMessage());
                continue;
            }
            for (FeriadoNacional nacional : nacionais) {
                if (isTemFeriadoGeralNoDia(pExistentes, nacional.getData())) {
                    continue;
                }
                Feriado novo = new Feriado();
                novo.setNome(nacional.getNome());
                novo.setDataInicial(Date.from(nacional.getData().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                novo.setRecorrente(false);
                novo.setOrigem(Feriado.ORIGEM_API);
                pExistentes.add(pGravador.gravar(novo));
                inseridos++;
            }
        }
        pAvisos.add(inseridos + " feriado(s) nacional(is) importado(s)");
        return inseridos;
    }

    private static boolean isAnoJaImportado(List<Feriado> pExistentes, int pAno) {
        for (Feriado feriado : pExistentes) {
            if (feriado.isOrigemApi() && !(feriado instanceof FolgaPessoal) && feriado.getDataInicial() != null
                    && Feriado.toLocalDate(feriado.getDataInicial()).getYear() == pAno) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTemFeriadoGeralNoDia(List<Feriado> pExistentes, LocalDate pDia) {
        for (Feriado feriado : pExistentes) {
            if (!(feriado instanceof FolgaPessoal) && feriado.isValeNoDia(pDia)) {
                return true;
            }
        }
        return false;
    }

}
