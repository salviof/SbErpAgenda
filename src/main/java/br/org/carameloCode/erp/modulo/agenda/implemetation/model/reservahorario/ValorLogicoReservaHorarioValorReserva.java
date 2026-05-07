package br.org.carameloCode.erp.modulo.agenda.implemetation.model.reservahorario;

import br.org.carameloCode.erp.modulo.agenda.api.model.reservahorario.ValorLogicoReservaHorario;
import br.org.carameloCode.erp.modulo.agenda.api.model.reservahorario.ValoresLogicosReservaHorario;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;

@ValorLogicoReservaHorario(calculo = ValoresLogicosReservaHorario.VALORRESERVA)
public class ValorLogicoReservaHorarioValorReserva
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoReservaHorarioValorReserva(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
