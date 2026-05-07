package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValidadorEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValidadoresEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario.ValidacaoEscopoPesquisaMelhorHorarioAtivo;

@ValidadorEscopoPesqHorarioPublicado(validador = ValidadoresEscopoPesqHorarioPublicado.ATIVO)
public class ValidacaoEscopoPesqHorarioPublicadoAtivo extends ValidacaoEscopoPesquisaMelhorHorarioAtivo {

    public ValidacaoEscopoPesqHorarioPublicadoAtivo(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

}
