/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda;

import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.Persistencia.dao.ControllerAbstratoSBPersistencia;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaHorariosDisponiveis;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.ClienteFeriadosBrasilApi.FeriadoNacional;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaFeriados;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;

/**
 *
 * @author salvio
 */
public class ModuloAgendaAdmin extends ControllerAbstratoSBPersistencia {

    public static ItfRespostaAcaoDoSistema disponibilidadeAtendimentoMerge(DisponibilidadeAtdmtPublico pDisponibilidade) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDisponibilidade), pDisponibilidade) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                atualizarEntidadeSetRetorno(pDisponibilidade);
                MapaHorariosDisponiveis.adicionarDisponibilidade((DisponibilidadeAtdmtPublico) getRetorno());
            }
        }.getResposta();

    }

    // ------------------------------------------------------------ feriados
    @InfoAgendaAdmin(acao = FabAcaoAdminAgenda.FERIADO_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema feriadoSalvarMerge(Feriado pFeriado) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pFeriado), pFeriado) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pFeriado.getData() == null) {
                    throw new ErroRegraDeNegocio("Informe a data do feriado");
                }
                if (UtilCRCStringValidador.isNuloOuEmbranco(pFeriado.getNome())) {
                    throw new ErroRegraDeNegocio("Informe a descrição do feriado");
                }
                if (pFeriado.getId() == null && UtilCRCStringValidador.isNuloOuEmbranco(pFeriado.getOrigem())) {
                    pFeriado.setOrigem(Feriado.ORIGEM_MANUAL);
                }
                atualizarEntidadeSetRetorno(pFeriado);
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }

    @InfoAgendaAdmin(acao = FabAcaoAdminAgenda.FERIADO_CTR_REMOVER)
    public static ItfRespostaAcaoDoSistema feriadoRemover(Feriado pFeriado) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pFeriado), pFeriado) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                removerEntidade(pFeriado);
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }

    @InfoAgendaAdmin(acao = FabAcaoAdminAgenda.FERIADO_CTR_IMPORTAR_NACIONAIS)
    public static ItfRespostaAcaoDoSistema feriadoImportarNacionais() {
        return importarFeriadosNacionais();
    }

    /**
     * Roda no primeiro dia de cada mês. Busca na BrasilAPI o ano atual e o
     * seguinte, mas só os anos que ainda não têm feriado importado: na prática
     * chama a API uma vez por ano.
     */
    @InfoAgendaAdmin(acao = FabAcaoAdminAgenda.FERIADO_CTR_IMPORTAR_NACIONAIS_AUTO_EXEC)
    public synchronized static ItfRespostaAcaoDoSistema feriadoImportarNacionaisAutoExec() {
        return importarFeriadosNacionais();
    }

    /**
     * Insere os feriados nacionais que ainda não existem. Grava sem
     * recorrente e com origem API, não insere numa data que já tem feriado
     * geral (manual ou importado) e nunca altera nem apaga nada.
     */
    private static ItfRespostaAcaoDoSistema importarFeriadosNacionais() {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(Feriado.class), new Feriado()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                List<Feriado> existentes = UtilSBPersistencia.getListaTodos(Feriado.class, getEMResposta());
                if (existentes == null) {
                    existentes = new ArrayList<>();
                }
                int anoAtual = LocalDate.now(ZoneId.of("America/Sao_Paulo")).getYear();
                int inseridos = 0;
                for (int ano = anoAtual; ano <= anoAtual + 1; ano++) {
                    if (isAnoJaImportado(existentes, ano)) {
                        continue;
                    }
                    List<FeriadoNacional> nacionais;
                    try {
                        nacionais = ClienteFeriadosBrasilApi.getFeriadosNacionais(ano);
                    } catch (ErroRegraDeNegocio ex) {
                        //um ano que falha não impede o outro; tenta de novo na próxima execução
                        addAviso(ex.getMessage());
                        continue;
                    }
                    for (FeriadoNacional nacional : nacionais) {
                        if (isTemFeriadoGeralNoDia(existentes, nacional.getData())) {
                            continue;
                        }
                        Feriado novo = new Feriado();
                        novo.setNome(nacional.getNome());
                        novo.setData(Date.from(nacional.getData().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                        novo.setRecorrente(false);
                        novo.setOrigem(Feriado.ORIGEM_API);
                        existentes.add(atualizarEntidade(novo));
                        inseridos++;
                    }
                }
                addAviso(inseridos + " feriado(s) nacional(is) importado(s)");
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }

    private static boolean isAnoJaImportado(List<Feriado> pExistentes, int pAno) {
        for (Feriado feriado : pExistentes) {
            if (feriado.isOrigemApi() && feriado.getData() != null && toLocalDate(feriado.getData()).getYear() == pAno) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTemFeriadoGeralNoDia(List<Feriado> pExistentes, LocalDate pDia) {
        for (Feriado feriado : pExistentes) {
            if (feriado.getAtendente() != null || feriado.getData() == null) {
                continue;
            }
            LocalDate data = toLocalDate(feriado.getData());
            if (feriado.isRecorrente()
                    ? data.getMonthValue() == pDia.getMonthValue() && data.getDayOfMonth() == pDia.getDayOfMonth()
                    : data.equals(pDia)) {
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
