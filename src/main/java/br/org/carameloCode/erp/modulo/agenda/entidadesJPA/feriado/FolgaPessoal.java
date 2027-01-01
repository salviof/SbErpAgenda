package br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado;

import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToOne;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Período sem atendimento de um usuário só (férias, folga, consulta).
 *
 * Fica na tabela Feriado (tipoFeriado = FolgaPessoal) e herda o período, o
 * recorrente e a origem. Só existe a partir do usuário, por isso o usuário vem
 * como parâmetro do prepararNovoObjeto.
 *
 * @author salvio
 */
@Entity
@InfoObjetoSB(tags = "Folga pessoal", plural = "Folgas pessoais", icone = "fa fa-umbrella-beach")
public class FolgaPessoal extends Feriado {

    @ManyToOne(targetEntity = UsuarioSB.class, fetch = FetchType.LAZY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA, label = "Usuário", obrigatorio = true, somenteLeitura = true)
    private UsuarioSB usuario;

    @Override
    @InfoPreparacaoObjeto(classesPrConstructorPrincipal = UsuarioSB.class)
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        super.prepararNovoObjeto(parametros);
        UsuarioSB pUsuario = getParametroInicialEnviado(UsuarioSB.class, parametros);
        if (pUsuario == null) {
            throw new ErroPreparandoObjeto(this, "A folga pessoal precisa do usuário");
        }
        setUsuario(pUsuario);
        setOrigem(ORIGEM_MANUAL);
    }

    public UsuarioSB getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioSB usuario) {
        this.usuario = usuario;
    }

}
