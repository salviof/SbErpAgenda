package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.ERPAgenda;
import br.org.carameloCode.erp.modulo.agenda.api.ItfERPAgenda;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValorLogicoEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValoresLogicosEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import java.util.List;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesquisaMelhorHorario;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;

@ValorLogicoEscopoPesqHorarioPublicado(calculo = ValoresLogicosEscopoPesqHorarioPublicado.ATENDENTESPOSSIVEIS)
public class ValorLogicoEscopoPesqHorarioPublicadoAtendentesPossiveis
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoEscopoPesqHorarioPublicadoAtendentesPossiveis(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {
        if (getEscopo().getAtendentesPossiveis() == null || getEscopo().getAtendentesPossiveis().isEmpty()) {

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
