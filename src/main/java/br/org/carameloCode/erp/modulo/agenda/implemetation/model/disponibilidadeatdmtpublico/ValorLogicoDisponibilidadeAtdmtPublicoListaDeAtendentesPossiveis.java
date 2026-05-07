package br.org.carameloCode.erp.modulo.agenda.implemetation.model.disponibilidadeatdmtpublico;

import br.org.carameloCode.erp.modulo.agenda.api.ERPAgenda;
import br.org.carameloCode.erp.modulo.agenda.api.ItfERPAgenda;
import br.org.carameloCode.erp.modulo.agenda.api.model.disponibilidadeatdmtpublico.ValoresLogicosDisponibilidadeAtdmtPublico;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import java.util.List;
import javax.persistence.EntityManager;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;

@ValorLogicoDisponibilidadeAtdmtPublico(calculo = ValoresLogicosDisponibilidadeAtdmtPublico.LISTADEATENDENTESPOSSIVEIS)
public class ValorLogicoDisponibilidadeAtdmtPublicoListaDeAtendentesPossiveis
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoDisponibilidadeAtdmtPublicoListaDeAtendentesPossiveis(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {

        if (getDisponibilidade().getListaDeAtendentesPossiveis() == null || getDisponibilidade().getListaDeAtendentesPossiveis().isEmpty()) {
            EntityManager em = UtilSBPersistencia.getEMDoContexto();

            ItfERPAgenda erpAgenda = ERPAgenda.PERSONALIZADO.getImplementacaoDoContexto();
            List<UsuarioSB> atendentesDisponiveis = erpAgenda.getListaAtendentesDisponiveis();
            List<UsuarioSB> usuariosClientes = erpAgenda.getListaClientesDisponiveis();
            atendentesDisponiveis.removeAll(usuariosClientes);
            getDisponibilidade().setListaDeAtendentesPossiveis((List) atendentesDisponiveis);
        }

        return getDisponibilidade().getListaDeAtendentesPossiveis();
    }

    public DisponibilidadeAtdmtPublico getDisponibilidade() {
        return (DisponibilidadeAtdmtPublico) getCampoInst().getObjetoDoAtributo();
    }
}
