package br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesqhorariopublicado;

import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValorLogicoEscopoPesqHorarioPublicado;
import br.org.carameloCode.erp.modulo.agenda.api.model.escopopesqhorariopublicado.ValoresLogicosEscopoPesqHorarioPublicado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.escopopesquisamelhorhorario.ValorLogicoEscopoPesquisaMelhorHorarioDatahoraMaximoPesquisa;

@ValorLogicoEscopoPesqHorarioPublicado(calculo = ValoresLogicosEscopoPesqHorarioPublicado.DATAHORAMAXIMOPESQUISA)
public class ValorLogicoEscopoPesqHorarioPublicadoDatahoraMaximoPesquisa
        extends
        ValorLogicoEscopoPesquisaMelhorHorarioDatahoraMaximoPesquisa {

    public ValorLogicoEscopoPesqHorarioPublicadoDatahoraMaximoPesquisa(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
