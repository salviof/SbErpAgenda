/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package br.org.carameloCode.erp.modulo.agenda.api;

import com.super_bits.modulosSB.SBCore.modulos.erp.InfoApiERPCarameloCode;
import com.super_bits.modulosSB.SBCore.modulos.erp.ItfApiErpSuperBits;

/**
 *
 * @author salvio
 */
@InfoApiERPCarameloCode(descricaoApi = "Erp Agenda", nomeApi = "agenda", slugInicial = "agd")
public enum ERPAgenda implements ItfApiErpSuperBits<ItfERPAgenda> {

    CRM_CARAMELO,
    PERSONALIZADO,
    CALENDLY;

    @Override
    public Class<? extends ItfERPAgenda> getInterface() {
        return ItfERPAgenda.class;
    }
    private static Boolean temExtencaoCaramelo;

    @Override
    public ItfERPAgenda getImplementacaoDoContexto() {
        switch (this) {
            case PERSONALIZADO:
                if (temExtencaoCaramelo == null) {
                    ItfERPAgenda implementacaoExtencao = ItfApiErpSuperBits.super.getImplementacaoDoContexto();

                    if (implementacaoExtencao == null) {
                        temExtencaoCaramelo = false;
                    } else {
                        return implementacaoExtencao;
                    }
                }
                if (temExtencaoCaramelo) {
                    return ItfApiErpSuperBits.super.getImplementacaoDoContexto();
                }
            case CRM_CARAMELO:
                return CRM_CARAMELO.getImplementacaoPadraoDoContexto();

            default:
                return ItfApiErpSuperBits.super.getImplementacaoDoContexto();
        }

    }

    public ItfERPAgenda getImplementacaoPadraoDoContexto() {
        switch (this) {
            case CRM_CARAMELO:
                return ItfApiErpSuperBits.super.getImplementacaoDoContexto();

            default:
                throw new AssertionError(this.name());

        }

    }

}
