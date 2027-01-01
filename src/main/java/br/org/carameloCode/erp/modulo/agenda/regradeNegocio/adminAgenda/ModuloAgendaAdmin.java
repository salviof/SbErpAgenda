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
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaFeriados;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import java.util.ArrayList;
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
                if (pFeriado.getDataInicial() == null) {
                    throw new ErroRegraDeNegocio("Informe a data inicial do feriado");
                }
                if (pFeriado.getDataFinal() != null && pFeriado.getDataFinal().before(pFeriado.getDataInicial())) {
                    throw new ErroRegraDeNegocio("A data final não pode ser antes da data inicial");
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
     * A regra fica no UtilImportacaoFeriados, que a ação automática do CRM
     * também usa.
     */
    private static ItfRespostaAcaoDoSistema importarFeriadosNacionais() {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(Feriado.class), new Feriado()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                List<Feriado> existentes = new ArrayList<>();
                List<Feriado> doBanco = UtilSBPersistencia.getListaTodos(Feriado.class, getEMResposta());
                if (doBanco != null) {
                    existentes.addAll(doBanco);
                }
                List<String> avisos = new ArrayList<>();
                UtilImportacaoFeriados.importarNacionais(existentes, novo -> atualizarEntidade(novo), avisos);
                for (String aviso : avisos) {
                    addAviso(aviso);
                }
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }
}
