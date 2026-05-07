package br.org.carameloCode.erp.modulo.agenda.implemetation.model.tipoagendamentoatdmpresencial;

import br.org.carameloCode.erp.modulo.agenda.api.model.tipoagendamentoatdmpresencial.ValorLogicoTipoAgendamentoAtdmPresencial;
import br.org.carameloCode.erp.modulo.agenda.api.model.tipoagendamentoatdmpresencial.ValoresLogicosTipoAgendamentoAtdmPresencial;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;

@ValorLogicoTipoAgendamentoAtdmPresencial(calculo = ValoresLogicosTipoAgendamentoAtdmPresencial.TEXTOLOCALIZACAOREUNIAOINSIDE)
public class ValorLogicoTipoAgendamentoAtdmPresencialTextoLocalizacaoReuniaoInSide
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoTipoAgendamentoAtdmPresencialTextoLocalizacaoReuniaoInSide(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
