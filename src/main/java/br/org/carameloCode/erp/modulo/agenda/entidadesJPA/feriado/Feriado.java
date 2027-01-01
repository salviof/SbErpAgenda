package br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado;

import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.Persistencia.registro.persistidos.EntidadeSimplesORM;
import com.super_bits.modulosSB.Persistencia.registro.persistidos.ListenerEntidadePadrao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * Dia sem atendimento na agenda: feriado para todos ou folga de um atendente.
 *
 * O TokenLinhaDoTempoDeLorean pula o dia quando há um feriado que vale para o
 * atendente pesquisado, a menos que a disponibilidade tenha ignorarFeriados.
 *
 * - Recorrente: vale todo ano no mesmo dia e mês (Natal, Tiradentes). Datas
 * móveis (Carnaval, Páscoa, Corpus Christi) entram sem recorrente, uma por ano.
 *
 * - Atendente vazio: vale para todos. Preenchido: folga só daquela pessoa.
 *
 * - Origem: API (importado da BrasilAPI, feriados nacionais) ou MANUAL. A
 * importação só insere e nunca altera nem apaga feriados manuais.
 *
 * @author salvio
 */
@Entity
@InfoObjetoSB(tags = "Feriado", plural = "Feriados", icone = "fa fa-calendar-times")
@EntityListeners(ListenerEntidadePadrao.class)
public class Feriado extends EntidadeSimplesORM {

    public static final String ORIGEM_API = "API";
    public static final String ORIGEM_MANUAL = "MANUAL";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.ID)
    private Long id;

    @InfoCampo(tipo = FabTipoAtributoObjeto.NOME, label = "Descrição", obrigatorio = true)
    private String nome;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DATA, label = "Data", obrigatorio = true)
    private Date data;

    @Column(nullable = false)
    @InfoCampo(tipo = FabTipoAtributoObjeto.VERDADEIRO_FALSO, label = "Repete todo ano",
            descricao = "Marcado, vale todo ano no mesmo dia e mês e o ano da data é ignorado. Datas móveis, como Carnaval, Páscoa e Corpus Christi, ficam sem marcar, uma por ano.")
    private boolean recorrente;

    @ManyToOne(targetEntity = UsuarioSB.class, fetch = FetchType.LAZY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA, label = "Atendente",
            descricao = "Vazio: feriado para todos. Preenchido: folga só deste atendente.")
    private UsuarioSB atendente;

    @Column(nullable = false, length = 20)
    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES, label = "Origem", somenteLeitura = true,
            descricao = "API (importado da BrasilAPI) ou MANUAL.")
    private String origem = ORIGEM_MANUAL;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public void setNome(String nome) {
        this.nome = nome;
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }

    public boolean isRecorrente() {
        return recorrente;
    }

    public void setRecorrente(boolean recorrente) {
        this.recorrente = recorrente;
    }

    public UsuarioSB getAtendente() {
        return atendente;
    }

    public void setAtendente(UsuarioSB atendente) {
        this.atendente = atendente;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public boolean isOrigemApi() {
        return ORIGEM_API.equals(origem);
    }

}
