package br.com.models;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class Processo {

    private UUID idProcesso;
    private String nomeProcesso;
    private Integer clockProcesso;
    private Integer parametroEleicao;
    private Integer porta;
    private List<ConexaoOutrosProcessos> conexaoOutrosProcessos;
    private List<Mensagem> mensagensRecebidas;
    private List<Mensagem> mensagensEnviadas;
    private Boolean iniciouEleicao;
    private String liderAtual;

    public Processo(UUID idProcesso, String nomeProcesso, Integer clockProcesso, Integer parametroEleicao, Integer porta, Boolean iniciouEleicao, String liderAtual) {
        this.idProcesso = idProcesso;
        this.nomeProcesso = nomeProcesso;
        this.clockProcesso = clockProcesso;
        this.parametroEleicao = parametroEleicao;
        this.porta = porta;
        this.conexaoOutrosProcessos = new ArrayList<>();
        this.mensagensRecebidas = new ArrayList<>();
        this.mensagensEnviadas = new ArrayList<>();
        this.iniciouEleicao = iniciouEleicao;
        this.liderAtual = liderAtual;
    }
}
