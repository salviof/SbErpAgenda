/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades;

import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.Persistencia.dao.ControllerAbstratoSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaHorariosDisponiveis;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.FolgaPessoal;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaFeriados;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.tipoAgendamentoPublico.TipoAgendamentoAtdmPublico;

/**
 *
 * @author sfurbino
 */
public class ModuloAgendamentoPublico extends ControllerAbstratoSBPersistencia {

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.MINHA_DISPONIBILIDADE_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema disponibilidadeAtendimentoMerge(DisponibilidadeAtdmtPublico pDisponibilidade) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDisponibilidade), pDisponibilidade) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                atualizarEntidadeSetRetorno(pDisponibilidade);
                MapaHorariosDisponiveis.adicionarDisponibilidade((DisponibilidadeAtdmtPublico) getRetorno());
            }
        }.getResposta();

    }

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.MINHA_DISPONIBILIDADE_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema reservaAtendimento(DisponibilidadeAtdmtPublico pDisponibilidade) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDisponibilidade), pDisponibilidade) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso()) {
                    MapaHorariosDisponiveis.loadReservasEDisponibilidadesPersistidos();
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                atualizarEntidadeConfigRetorno(pDisponibilidade);
                MapaHorariosDisponiveis.adicionarDisponibilidade((DisponibilidadeAtdmtPublico) getRetorno());

            }
        }.getResposta();

    }

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.TIPO_RESERVA_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema atualizarMeuEscopoClientePadrao(TipoAgendamentoAtdmPublico pTipoAgendamento) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pTipoAgendamento), pTipoAgendamento) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                TipoAgendamentoAtdmPublico tipoAgendamento = atualizarEntidade(pTipoAgendamento);
                setRetorno(tipoAgendamento);

            }
        }.getResposta();

    }

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.ESCOPO_AGENDAMENTO_PUBLICO_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema escopoPublicoSalvarMerge(EscopoPesqHorarioPublicado pEscopo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pEscopo), pEscopo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                EscopoPesqHorarioPublicado escopo = atualizarEntidade(pEscopo);
                setRetorno(escopo);

            }
        }.getResposta();

    }

    // ------------------------------------------------------------ minhas folgas
    /**
     * A pessoa só grava folga própria: uma folga nova sem usuário recebe o
     * usuário logado, e uma folga de outra pessoa é recusada.
     */
    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.MINHA_FOLGA_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema minhaFolgaSalvarMerge(FolgaPessoal pFolga) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pFolga), pFolga) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                UsuarioSB usuarioLogado = SBCore.getUsuarioLogado() instanceof UsuarioSB ? (UsuarioSB) SBCore.getUsuarioLogado() : null;
                if (usuarioLogado == null || usuarioLogado.getId() == null) {
                    throw new ErroRegraDeNegocio("Entre no sistema para cadastrar sua folga");
                }
                if (pFolga.getUsuario() == null) {
                    pFolga.setUsuario(loadEntidade(usuarioLogado));
                }
                if (!usuarioLogado.getId().equals(pFolga.getUsuario().getId())) {
                    throw new ErroRegraDeNegocio("Você só pode cadastrar as suas próprias folgas");
                }
                if (pFolga.getId() != null) {
                    FolgaPessoal gravada = loadEntidade(pFolga);
                    if (gravada != null && gravada.getUsuario() != null && !usuarioLogado.getId().equals(gravada.getUsuario().getId())) {
                        throw new ErroRegraDeNegocio("Você só pode alterar as suas próprias folgas");
                    }
                }
                if (pFolga.getDataInicial() == null) {
                    throw new ErroRegraDeNegocio("Informe a data inicial da folga");
                }
                if (pFolga.getDataFinal() != null && pFolga.getDataFinal().before(pFolga.getDataInicial())) {
                    throw new ErroRegraDeNegocio("A data final não pode ser antes da data inicial");
                }
                if (UtilCRCStringValidador.isNuloOuEmbranco(pFolga.getNome())) {
                    throw new ErroRegraDeNegocio("Informe a descrição da folga");
                }
                pFolga.setOrigem(Feriado.ORIGEM_MANUAL);
                atualizarEntidadeSetRetorno(pFolga);
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.MINHA_FOLGA_CTR_REMOVER)
    public static ItfRespostaAcaoDoSistema minhaFolgaRemover(FolgaPessoal pFolga) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pFolga), pFolga) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                FolgaPessoal gravada = loadEntidade(pFolga);
                if (gravada == null) {
                    throw new ErroRegraDeNegocio("Folga não encontrada");
                }
                if (SBCore.getUsuarioLogado() == null || gravada.getUsuario() == null
                        || !gravada.getUsuario().getId().equals(SBCore.getUsuarioLogado().getId())) {
                    throw new ErroRegraDeNegocio("Você só pode remover as suas próprias folgas");
                }
                removerEntidade(gravada);
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }

}
