package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValorLogicoEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValoresLogicosEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario.ValorLogicoEscopoPesquisaMelhorHorarioTokenDeAcesso;

@ValorLogicoEscopoPesqHorarioPublicado(calculo = ValoresLogicosEscopoPesqHorarioPublicado.TOKENDEACESSO)
public class ValorLogicoEscopoPesqHorarioPublicadoTokenDeAcesso
        extends
        ValorLogicoEscopoPesquisaMelhorHorarioTokenDeAcesso {

    public ValorLogicoEscopoPesqHorarioPublicadoTokenDeAcesso(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
