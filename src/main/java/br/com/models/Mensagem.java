package br.com.models;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class Mensagem implements Serializable {

    private static final long serialVersionUID = 1L;

    private UUID idMensagem;
    private String processoRemetente;
    private String processoDestinatario;
    private LocalDateTime dataMensagem;
    private Integer clockMensagem;
    private String conteudoMensagem;
    private TipoMensagem tipoMensagem;
    private String iniciouEleicao;
    private Integer parametroEleicaoMaior;
    private List<String> percorreu;
}
