package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValorLogicoEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValoresLogicosEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario.ValorLogicoEscopoPesquisaMelhorHorarioDiaSemanaDomingo;

@ValorLogicoEscopoPesqHorarioPublicado(calculo = ValoresLogicosEscopoPesqHorarioPublicado.DIASEMANADOMINGO)
public class ValorLogicoEscopoPesqHorarioPublicadoDiaSemanaDomingo
        extends
        ValorLogicoEscopoPesquisaMelhorHorarioDiaSemanaDomingo {

    public ValorLogicoEscopoPesqHorarioPublicadoDiaSemanaDomingo(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
