package br.org.carameloCode.erp.modulo.agenda.implemetation.model.reservahoraremotovideo;

import br.org.carameloCode.erp.modulo.agenda.api.model.teste.reservahorariovideoconferencia.ValorLogicoReservaHorarioVideoConferencia;
import br.org.carameloCode.erp.modulo.agenda.api.model.teste.reservahorariovideoconferencia.ValoresLogicosReservaHorarioVideoConferencia;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.ReservaHoraRemotoVideo;

@ValorLogicoReservaHorarioVideoConferencia(calculo = ValoresLogicosReservaHorarioVideoConferencia.LINKCONFERENCIAFOIDEFINIDO)
public class ValorLogicoReservaHoraRemotoVideoLinkConferenciaFoiDefinido
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoReservaHoraRemotoVideoLinkConferenciaFoiDefinido(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {
        getReservaHorarioVideoConferencia().setLinkConferenciaFoiDefinido(getReservaHorarioVideoConferencia().getLinkConferencia() != null);
        return getReservaHorarioVideoConferencia().isLinkConferenciaFoiDefinido();
    }

    public ReservaHoraRemotoVideo getReservaHorarioVideoConferencia() {
        return (ReservaHoraRemotoVideo) getCampoInst().getObjetoDoAtributo();
    }
}
