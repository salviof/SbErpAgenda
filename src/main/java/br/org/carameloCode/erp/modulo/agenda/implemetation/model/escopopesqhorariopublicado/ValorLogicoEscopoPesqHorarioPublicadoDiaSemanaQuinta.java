package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValorLogicoEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValoresLogicosEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario.ValorLogicoEscopoPesquisaMelhorHorarioDiaSemanaQuinta;

@ValorLogicoEscopoPesqHorarioPublicado(calculo = ValoresLogicosEscopoPesqHorarioPublicado.DIASEMANAQUINTA)
public class ValorLogicoEscopoPesqHorarioPublicadoDiaSemanaQuinta
        extends
        ValorLogicoEscopoPesquisaMelhorHorarioDiaSemanaQuinta {

    public ValorLogicoEscopoPesqHorarioPublicadoDiaSemanaQuinta(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
