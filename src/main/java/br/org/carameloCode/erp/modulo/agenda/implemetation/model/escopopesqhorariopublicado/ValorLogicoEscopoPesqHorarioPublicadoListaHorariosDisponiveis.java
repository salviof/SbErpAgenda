package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValorLogicoEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValoresLogicosEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario.ValorLogicoEscopoPesquisaMelhorHorarioListaHorariosDisponiveis;

@ValorLogicoEscopoPesqHorarioPublicado(calculo = ValoresLogicosEscopoPesqHorarioPublicado.LISTAHORARIOSDISPONIVEIS)
public class ValorLogicoEscopoPesqHorarioPublicadoListaHorariosDisponiveis
        extends
        ValorLogicoEscopoPesquisaMelhorHorarioListaHorariosDisponiveis {

    public ValorLogicoEscopoPesqHorarioPublicadoListaHorariosDisponiveis(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
