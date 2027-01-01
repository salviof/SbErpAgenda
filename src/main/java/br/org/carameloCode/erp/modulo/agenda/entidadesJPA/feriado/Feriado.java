package br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado;

import com.super_bits.modulosSB.Persistencia.registro.persistidos.EntidadeSimplesORM;
import com.super_bits.modulosSB.Persistencia.registro.persistidos.ListenerEntidadePadrao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * Período sem atendimento na agenda, para todos os atendentes.
 *
 * A filha FolgaPessoal guarda, na mesma tabela, um período sem atendimento de
 * um usuário só. O TokenLinhaDoTempoDeLorean pula o dia que cai num feriado,
 * ou numa folga do atendente pesquisado, a menos que a disponibilidade tenha
 * ignorarFeriados.
 *
 * - Data final vazia: vale só a data inicial. Preenchida: vale o período todo,
 * as duas datas incluídas (recesso de fim de ano, Carnaval, férias).
 *
 * - Recorrente: vale todo ano no mesmo período de dia e mês, e o ano das datas
 * é ignorado. Um período que vira o ano (24/12 a 02/01) também funciona. Datas
 * móveis (Carnaval, Páscoa, Corpus Christi) entram sem recorrente, uma por ano.
 *
 * - Origem: API (importado da BrasilAPI, feriados nacionais) ou MANUAL. A
 * importação só insere e nunca altera nem apaga nada.
 *
 * @author salvio
 */
@Entity
@InfoObjetoSB(tags = "Feriado", plural = "Feriados", icone = "fa fa-calendar-times")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoFeriado")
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
    @InfoCampo(tipo = FabTipoAtributoObjeto.DATA, label = "Data inicial", obrigatorio = true)
    private Date dataInicial;

    @Temporal(TemporalType.DATE)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DATA, label = "Data final",
            descricao = "Vazia: vale só a data inicial. Preenchida: vale o período todo, as duas datas incluídas.")
    private Date dataFinal;

    @Column(nullable = false)
    @InfoCampo(tipo = FabTipoAtributoObjeto.VERDADEIRO_FALSO, label = "Repete todo ano",
            descricao = "Marcado, vale todo ano no mesmo período de dia e mês e o ano das datas é ignorado. Datas móveis, como Carnaval, Páscoa e Corpus Christi, ficam sem marcar, uma por ano.")
    private boolean recorrente;

    @Column(nullable = false, length = 20)
    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES, label = "Origem", somenteLeitura = true,
            descricao = "API (importado da BrasilAPI) ou MANUAL.")
    private String origem = ORIGEM_MANUAL;

    /**
     * @param pDia dia varrido
     * @return true se o dia cai no período deste feriado
     */
    public boolean isValeNoDia(LocalDate pDia) {
        if (pDia == null || dataInicial == null) {
            return false;
        }
        LocalDate inicio = toLocalDate(dataInicial);
        LocalDate fim = dataFinal == null ? inicio : toLocalDate(dataFinal);
        if (fim.isBefore(inicio)) {
            fim = inicio;
        }
        return isValeNoDia(pDia, inicio, fim, recorrente);
    }

    /**
     * Regra do período, separada para o MapaFeriados usar sem a entidade.
     */
    public static boolean isValeNoDia(LocalDate pDia, LocalDate pInicio, LocalDate pFim, boolean pRecorrente) {
        if (!pRecorrente) {
            return !pDia.isBefore(pInicio) && !pDia.isAfter(pFim);
        }
        if (pInicio.until(pFim).toTotalMonths() >= 12) {
            //período de um ano ou mais, repetido todo ano, cobre o ano inteiro
            return true;
        }
        MonthDay dia = MonthDay.from(pDia);
        MonthDay inicio = MonthDay.from(pInicio);
        MonthDay fim = MonthDay.from(pFim);
        if (!inicio.isAfter(fim)) {
            return !dia.isBefore(inicio) && !dia.isAfter(fim);
        }
        //período que vira o ano, como 24/12 a 02/01
        return !dia.isBefore(inicio) || !dia.isAfter(fim);
    }

    public static LocalDate toLocalDate(Date pData) {
        if (pData == null) {
            return null;
        }
        if (pData instanceof java.sql.Date) {
            return ((java.sql.Date) pData).toLocalDate();
        }
        return pData.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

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

    public Date getDataInicial() {
        return dataInicial;
    }

    public void setDataInicial(Date dataInicial) {
        this.dataInicial = dataInicial;
    }

    public Date getDataFinal() {
        return dataFinal;
    }

    public void setDataFinal(Date dataFinal) {
        this.dataFinal = dataFinal;
    }

    public boolean isRecorrente() {
        return recorrente;
    }

    public void setRecorrente(boolean recorrente) {
        this.recorrente = recorrente;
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
