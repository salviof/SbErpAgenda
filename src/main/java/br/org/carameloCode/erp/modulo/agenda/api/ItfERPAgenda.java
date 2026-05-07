/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.org.carameloCode.erp.modulo.agenda.api;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.HorarioDisponivelAtendimentoPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesqHorarioPublicado;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import java.util.List;

/**
 *
 * @author salvio
 */
public interface ItfERPAgenda {

    public List<HorarioDisponivelAtendimentoPublico> horariosDisponiveis(EscopoPesqHorarioPublicado pEscopoPesquisa);

    public List<UsuarioSB> getListaClientesDisponiveis();

    public List<UsuarioSB> getListaAtendentesDisponiveis();

}
