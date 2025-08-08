package br.com.models;

import lombok.Data;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

@Data
public class ConexaoOutrosProcessos {
    private String nomeProcesso;
    private ObjectOutputStream objectOutputStream;
    private ObjectInputStream objectInputStream;
    private Integer parametroEleicao;
    private Integer porta;
}
