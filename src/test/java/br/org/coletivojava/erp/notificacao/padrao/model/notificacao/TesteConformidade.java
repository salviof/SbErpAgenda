/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivojava.erp.notificacao.padrao.model.notificacao;

import br.org.coletivoJava.testes.erp.ConfigCoreApiNotificacaoSBTestes;
import br.org.coletivoJava.testes.erp.ConfigPersistenciaTestesAgenda;
import com.super_bits.modulosSB.Persistencia.ConfigGeral.SBPersistencia;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import org.junit.Test;
import testesFW.TesteJunitJPAModuloERP;

/**
 *
 * @author salvio
 */
public class TesteConformidade extends TesteJunitJPAModuloERP {

    @Override
    protected void configAmbienteDesevolvimento() {
        SBCore.configurar(new ConfigCoreApiNotificacaoSBTestes(), SBCore.ESTADO_APP.DESENVOLVIMENTO);
        SBPersistencia.configuraJPA(new ConfigPersistenciaTestesAgenda(), true, true);

    }

    @Test
    public void teste() {

        gerarCodigoModelProjeto();

    }
}
