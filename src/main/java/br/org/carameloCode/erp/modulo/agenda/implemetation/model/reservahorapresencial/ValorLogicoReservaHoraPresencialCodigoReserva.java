package br.org.carameloCode.erp.modulo.agenda.implemetation.model.reservahorapresencial;

import br.org.carameloCode.erp.modulo.agenda.api.model.teste.reservahorarioencontropresencial.ValorLogicoReservaHorarioEncontroPresencial;
import br.org.carameloCode.erp.modulo.agenda.api.model.teste.reservahorarioencontropresencial.ValoresLogicosReservaHorarioEncontroPresencial;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;

@ValorLogicoReservaHorarioEncontroPresencial(calculo = ValoresLogicosReservaHorarioEncontroPresencial.CODIGORESERVA)
public class ValorLogicoReservaHoraPresencialCodigoReserva
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoReservaHoraPresencialCodigoReserva(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }
}
