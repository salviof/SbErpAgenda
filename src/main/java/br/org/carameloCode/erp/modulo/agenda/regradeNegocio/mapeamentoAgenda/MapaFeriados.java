package br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.FolgaPessoal;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;

/**
 * Cache em memória dos feriados e folgas pessoais, consultado pelo TokenLinhaDoTempoDeLorean a
 * cada dia varrido. É recarregado quando um feriado é salvo ou importado, e
 * sozinho a cada hora, para valer também o que outro servidor gravou.
 *
 * @author salvio
 */
public final class MapaFeriados {

    private static final long VALIDADE_CACHE_MS = 60 * 60 * 1000L;

    private static volatile List<FeriadoEmCache> feriados;
    private static volatile long carregadoEm;

    private MapaFeriados() {
    }

    /**
     * Cópia do que o DeLorean precisa, sem o EntityManager, para o cache não
     * segurar entidades ligadas a uma sessão fechada.
     */
    private static class FeriadoEmCache {

        private final LocalDate inicio;
        private final LocalDate fim;
        private final boolean recorrente;
        /**
         * null num feriado geral; o usuário numa FolgaPessoal.
         */
        private final Long idUsuario;

        FeriadoEmCache(Feriado pFeriado) {
            inicio = Feriado.toLocalDate(pFeriado.getDataInicial());
            LocalDate dataFinal = Feriado.toLocalDate(pFeriado.getDataFinal());
            fim = dataFinal == null || dataFinal.isBefore(inicio) ? inicio : dataFinal;
            recorrente = pFeriado.isRecorrente();
            if (pFeriado instanceof FolgaPessoal) {
                UsuarioSB usuario = ((FolgaPessoal) pFeriado).getUsuario();
                idUsuario = usuario == null ? null : usuario.getId();
            } else {
                idUsuario = null;
            }
        }

        boolean isValeNoDia(LocalDate pDia) {
            return Feriado.isValeNoDia(pDia, inicio, fim, recorrente);
        }

        boolean isGeral() {
            return idUsuario == null;
        }
    }

    public static synchronized void recarregar() {
        EntityManager em = UtilSBPersistencia.getNovoEM();
        try {
            List<Feriado> todos = UtilSBPersistencia.getListaTodos(Feriado.class, em);
            List<FeriadoEmCache> novos = new ArrayList<>();
            if (todos != null) {
                for (Feriado feriado : todos) {
                    if (feriado.getDataInicial() == null) {
                        continue;
                    }
                    if (feriado instanceof FolgaPessoal && ((FolgaPessoal) feriado).getUsuario() == null) {
                        //folga sem usuário não vira feriado geral
                        continue;
                    }
                    novos.add(new FeriadoEmCache(feriado));
                }
            }
            feriados = novos;
            carregadoEm = System.currentTimeMillis();
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    private static List<FeriadoEmCache> getFeriados() {
        if (feriados == null || System.currentTimeMillis() - carregadoEm > VALIDADE_CACHE_MS) {
            recarregar();
        }
        return feriados;
    }

    /**
     * @param pDia dia varrido
     * @param pAtendente atendente pesquisado; null considera só os feriados
     * gerais
     * @return true se o dia cai num feriado geral, ou numa folga pessoal do
     * atendente
     */
    public static boolean isFeriado(LocalDate pDia, UsuarioSB pAtendente) {
        if (pDia == null) {
            return false;
        }
        Long idAtendente = pAtendente == null ? null : pAtendente.getId();
        for (FeriadoEmCache feriado : getFeriados()) {
            if (feriado.isValeNoDia(pDia) && (feriado.isGeral() || feriado.idUsuario.equals(idAtendente))) {
                return true;
            }
        }
        return false;
    }

}
