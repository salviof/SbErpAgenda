package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario;

import br.org.carameloCode.erp.modulo.agenda.api.ERPAgenda;
import br.org.carameloCode.erp.modulo.agenda.api.ItfERPAgenda;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesquisamelhorhorario.ValorLogicoEscopoPesquisaMelhorHorario;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesquisamelhorhorario.ValoresLogicosEscopoPesquisaMelhorHorario;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import java.util.List;
import javax.persistence.EntityManager;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesquisaMelhorHorario;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;

@ValorLogicoEscopoPesquisaMelhorHorario(calculo = ValoresLogicosEscopoPesquisaMelhorHorario.ATENDENTESPOSSIVEIS)
public class ValorLogicoEscopoPesquisaMelhorHorarioAtendentesPossiveis
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoEscopoPesquisaMelhorHorarioAtendentesPossiveis(
            ItfCampoInstanciado pCampo) {
        super(pCampo);

    }

    @Override
    public Object getValor(Object... pEntidade) {
        if (getEscopo().getAtendentesPossiveis() == null || getEscopo().getAtendentesPossiveis().isEmpty()) {
            EntityManager em = UtilSBPersistencia.getEMDoContexto();
            ItfERPAgenda erpAgenda = ERPAgenda.PERSONALIZADO.getImplementacaoDoContexto();
            List<UsuarioSB> atendentesDisponiveis = erpAgenda.getListaAtendentesDisponiveis();
            List<UsuarioSB> usuariosClientes = erpAgenda.getListaClientesDisponiveis();

            atendentesDisponiveis.removeAll(usuariosClientes);
            getEscopo().setAtendentesPossiveis((List) atendentesDisponiveis);
        }
        return getEscopo().getAtendentesPossiveis();
    }

    public EscopoPesquisaMelhorHorario getEscopo() {
        return (EscopoPesquisaMelhorHorario) getCampoInst().getObjetoDoAtributo();
    }

}
