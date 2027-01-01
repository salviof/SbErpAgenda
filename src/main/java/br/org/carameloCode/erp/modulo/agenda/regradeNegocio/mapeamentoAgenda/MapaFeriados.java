package br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;

/**
 * Cache em memória dos feriados, consultado pelo TokenLinhaDoTempoDeLorean a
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

        private final LocalDate data;
        private final boolean recorrente;
        private final Long idAtendente;

        FeriadoEmCache(Feriado pFeriado) {
            data = toLocalDate(pFeriado.getData());
            recorrente = pFeriado.isRecorrente();
            idAtendente = pFeriado.getAtendente() == null ? null : pFeriado.getAtendente().getId();
        }

        boolean isValeNoDia(LocalDate pDia) {
            if (recorrente) {
                return data.getMonthValue() == pDia.getMonthValue() && data.getDayOfMonth() == pDia.getDayOfMonth();
            }
            return data.equals(pDia);
        }

        boolean isValeParaAtendente(Long pIdAtendente) {
            return idAtendente == null || idAtendente.equals(pIdAtendente);
        }
    }

    public static synchronized void recarregar() {
        EntityManager em = UtilSBPersistencia.getNovoEM();
        try {
            List<Feriado> todos = UtilSBPersistencia.getListaTodos(Feriado.class, em);
            List<FeriadoEmCache> novos = new ArrayList<>();
            if (todos != null) {
                for (Feriado feriado : todos) {
                    if (feriado.getData() != null) {
                        novos.add(new FeriadoEmCache(feriado));
                    }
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
     * @return true se há feriado geral, ou folga do atendente, nesse dia
     */
    public static boolean isFeriado(LocalDate pDia, UsuarioSB pAtendente) {
        if (pDia == null) {
            return false;
        }
        Long idAtendente = pAtendente == null ? null : pAtendente.getId();
        for (FeriadoEmCache feriado : getFeriados()) {
            if (feriado.isValeNoDia(pDia) && (idAtendente == null ? feriado.idAtendente == null : feriado.isValeParaAtendente(idAtendente))) {
                return true;
            }
        }
        return false;
    }

    private static LocalDate toLocalDate(Date pData) {
        if (pData instanceof java.sql.Date) {
            return ((java.sql.Date) pData).toLocalDate();
        }
        return pData.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

}
