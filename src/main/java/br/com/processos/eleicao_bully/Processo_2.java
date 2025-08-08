package br.com.processos.eleicao_bully;

import br.com.models.ConexaoOutrosProcessos;
import br.com.models.Mensagem;
import br.com.models.Processo;
import br.com.models.TipoMensagem;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.time.LocalDateTime;
import java.util.*;

public class Processo_2 {

    private static Processo processo;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        processo = new Processo(UUID.randomUUID(), "Processo 2", 0, 2, 50052, false, "Processo 4");

        // Criamos essa estrutura de repetição para o processo em questão ter conhecimento dos outros processos
        for (int i = 1; i <= 4; i++) {
            if (i != processo.getParametroEleicao()) {
                ConexaoOutrosProcessos conexao = new ConexaoOutrosProcessos();
                conexao.setNomeProcesso("Processo " + i);
                conexao.setParametroEleicao(i);
                conexao.setPorta(50050 + i);
                processo.getConexaoOutrosProcessos().add(conexao);
            }
        }

        // Criamos essa thread para receber mensagens dos outros processos, a partir da criação de um socket
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(processo.getPorta())){
                while (true) {
                    Socket socket = serverSocket.accept();

                    new Thread(() -> {
                        try {
                            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());

                            while (true) {
                                Mensagem mensagem = (Mensagem) in.readObject();

                                processo.setClockProcesso(Math.max(processo.getClockProcesso(), mensagem.getClockMensagem()) + 1);

                                if (mensagem.getTipoMensagem().equals(TipoMensagem.INTERACAO)) {
                                    processo.getMensagensRecebidas().add(mensagem);

                                    System.out.println("\n\n------------------------------------");
                                    System.out.println("Mensagem Recebida:");
                                    System.out.println("CLOCK: " + mensagem.getClockMensagem());
                                    System.out.println("Destinatário: " + mensagem.getProcessoRemetente());
                                    System.out.println("Conteudo: " + mensagem.getConteudoMensagem());
                                    System.out.println("------------------------------------");

                                    Mensagem resposta = new Mensagem();
                                    resposta.setConteudoMensagem("Mensagem recebida com sucesso!");
                                    resposta.setProcessoRemetente(processo.getNomeProcesso());
                                    resposta.setProcessoDestinatario(mensagem.getProcessoRemetente());
                                    out.writeObject(resposta);
                                    out.flush();
                                }

                                if (mensagem.getTipoMensagem().equals(TipoMensagem.ELEICAO)) {
                                    System.out.println("\n\n------------------------------------");
                                    System.out.println("Mensagem Recebida:");
                                    System.out.println("CLOCK: " + mensagem.getClockMensagem());
                                    System.out.println("Destinatário: " + mensagem.getProcessoRemetente());
                                    System.out.println("Conteudo: " + mensagem.getConteudoMensagem());
                                    System.out.println("------------------------------------");

                                    Mensagem resposta = new Mensagem();
                                    resposta.setConteudoMensagem("Mensagem de eleição recebida com sucesso!");
                                    resposta.setProcessoRemetente(processo.getNomeProcesso());
                                    resposta.setProcessoDestinatario(mensagem.getProcessoRemetente());
                                    out.writeObject(resposta);
                                    out.flush();

                                    processo.setLiderAtual(processo.getNomeProcesso());

                                    InetAddress group = InetAddress.getByName("230.0.0.0");
                                    MulticastSocket multicastSocket = new MulticastSocket();

                                    String mensagemNovoLiver = processo.getNomeProcesso();
                                    byte[] buffer = mensagemNovoLiver.getBytes();

                                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length, group, 50060);
                                    multicastSocket.send(packet);
                                }
                            }
                        } catch (IOException | ClassNotFoundException e) {
                            System.out.println("\nConexão com processo finalizada!");
                        }
                    }).start();
                }
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }

        }).start();

        // Adicionamos está thread para criar uma conexão multicast e receber a mensagem quando o novo lider for eleito
        new Thread(() -> {
            try {
                InetAddress group = InetAddress.getByName("230.0.0.0");

                MulticastSocket multicastSocket = new MulticastSocket(50060);
                multicastSocket.joinGroup(group);

                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    multicastSocket.receive(packet);

                    String novoLider = new String(packet.getData(), 0, packet.getLength());

                    System.out.println("\nNovo Líder: " + novoLider);

                    processo.setLiderAtual(novoLider);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        // Adicionamos este trecho de código para esperar a inicialização de todos os processos, antes de seguir a execução do código
        try {
            Thread.sleep(20000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Criamos essa estrutura de repetição para realizar conexão com todos os processos e salvar in o out, para envio de mensagens e recebimento de mensagens
        for (ConexaoOutrosProcessos conexao : processo.getConexaoOutrosProcessos()) {
            new Thread(() -> {
                long inicioTentativa = System.currentTimeMillis();
                while (true) {
                    try {
                        Socket socket = new Socket("localhost", conexao.getPorta());

                        ObjectOutputStream objectOutputStream = new ObjectOutputStream(socket.getOutputStream());
                        ObjectInputStream objectInputStream = new ObjectInputStream(socket.getInputStream());

                        conexao.setObjectOutputStream(objectOutputStream);
                        conexao.setObjectInputStream(objectInputStream);

                        System.out.println("Conexão estabelecida com processo: " + conexao.getNomeProcesso());
                        break;
                    } catch (IOException e) {
                        System.err.println("Não foi possível conectar ao " + conexao.getNomeProcesso());
                        if (System.currentTimeMillis() - inicioTentativa >= 10000) {
                            System.err.println("Conexão com processo " + conexao.getNomeProcesso() + " não foi estabelecida!");
                            break;
                        }
                    }
                }
            }).start();
        }

        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        exibirMenu();
    }

    // Função para mostrar o menu no terminal, para interação com o sistema
    private static void exibirMenu() {
        int opcao = 0;
        while (opcao != 5) {
            System.out.println("\n----- Menu " + processo.getNomeProcesso() + " ----- CLOCK: " + processo.getClockProcesso());
            System.out.println("1 - Enviar mensagem para outro processo");
            System.out.println("2 - Ver líder atual");
            System.out.println("5 - Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = scanner.nextInt();
                scanner.nextLine();

                switch (opcao) {
                    case 1:
                        enviarMensagem();
                        break;
                    case 2:
                        System.out.println("Líder atual: " + processo.getLiderAtual());
                        break;
                    case 5:
                        System.out.println("Saindo de " + processo.getNomeProcesso());
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Opção inválida");
                }
            } catch (InputMismatchException e) {
                System.out.println("Valor descrito inválido");
                scanner.nextLine();
            }
        }
    }

    // Função para enviar mensagens para outros processos
    private static void enviarMensagem() {
        System.out.print("Nome do processo destino: ");
        String nomeProcessoDestino = scanner.nextLine();

        if (Objects.equals(nomeProcessoDestino, processo.getNomeProcesso())) {
            System.out.println("Você informou o nome do atual processo!");
            return;
        }

        System.out.print("Digite o conteúdo da mensagem: ");
        String conteudo = scanner.nextLine();

        processo.setClockProcesso(processo.getClockProcesso() + 1);

        Mensagem mensagem = new Mensagem();
        mensagem.setIdMensagem(UUID.randomUUID());
        mensagem.setProcessoRemetente(processo.getNomeProcesso());
        mensagem.setProcessoDestinatario(nomeProcessoDestino);
        mensagem.setDataMensagem(LocalDateTime.now());
        mensagem.setClockMensagem(processo.getClockProcesso());
        mensagem.setConteudoMensagem(conteudo);
        mensagem.setTipoMensagem(TipoMensagem.INTERACAO);

        try {
            // Estamos utilizando stream para pegar a conexão correta do processo destino
            ConexaoOutrosProcessos conexaoProcesso = processo.getConexaoOutrosProcessos().stream().filter(processo -> processo.getNomeProcesso().equals(nomeProcessoDestino)).findFirst().orElse(null);

            if (conexaoProcesso != null) {
                conexaoProcesso.getObjectOutputStream().writeObject(mensagem);
                conexaoProcesso.getObjectOutputStream().flush();

                System.out.println("\n------------------------------------");
                System.out.println("Mensagem Enviada:");
                System.out.println("CLOCK: " + mensagem.getClockMensagem());
                System.out.println("Destinatário: " + mensagem.getProcessoDestinatario());
                System.out.println("Conteudo: " + mensagem.getConteudoMensagem());
                System.out.println("------------------------------------");

                System.out.println("\nAguardando confirmação de recebimento do : " + conexaoProcesso.getNomeProcesso());

                Mensagem resposta = (Mensagem) conexaoProcesso.getObjectInputStream().readObject();

                System.out.println("\n------------------------------------");
                System.out.println("Resposta Recebida:");
                System.out.println("Remetente: " + resposta.getProcessoRemetente());
                System.out.println("Conteudo: " + resposta.getConteudoMensagem());
                System.out.println("------------------------------------");
            } else {
                System.out.println("O processo informado como destino não foi encontrado!");
            }
        } catch (IOException | ClassNotFoundException e) {

            System.err.println("\nA mensagem não foi recebida.");

            if (processo.getLiderAtual().equals(mensagem.getProcessoDestinatario())) {
                // Se a mensagem não foi recebida, e o destinatário era o líder, é iniciada uma nova eleição
                List<ConexaoOutrosProcessos> conexoes = processo.getConexaoOutrosProcessos();
                conexoes.remove(processo.getConexaoOutrosProcessos().stream().filter(proc -> proc.getNomeProcesso().equals(nomeProcessoDestino)).findFirst().orElse(null));
                conexoes.sort(Comparator.comparingInt(ConexaoOutrosProcessos::getParametroEleicao).reversed());


                for (ConexaoOutrosProcessos conexao : conexoes) {
                    if (conexao.getParametroEleicao() > processo.getParametroEleicao()) {
                        Mensagem mensagemEleicao = new Mensagem();
                        mensagemEleicao.setIdMensagem(UUID.randomUUID());
                        mensagemEleicao.setConteudoMensagem("O líder saiu do ar, iniciei a eleição!");
                        mensagemEleicao.setClockMensagem(processo.getClockProcesso());
                        mensagemEleicao.setTipoMensagem(TipoMensagem.ELEICAO);
                        mensagemEleicao.setDataMensagem(LocalDateTime.now());
                        mensagemEleicao.setProcessoRemetente(processo.getNomeProcesso());
                        mensagemEleicao.setProcessoDestinatario(conexao.getNomeProcesso());

                        try {
                            ConexaoOutrosProcessos conexaoProcesso = processo.getConexaoOutrosProcessos().stream().filter(processo -> processo.getNomeProcesso().equals(conexao.getNomeProcesso())).findFirst().orElse(null);

                            if (conexaoProcesso != null) {
                                conexaoProcesso.getObjectOutputStream().writeObject(mensagemEleicao);
                                conexaoProcesso.getObjectOutputStream().flush();

                                System.out.println("\n------------------------------------");
                                System.out.println("Mensagem de Eleição Enviada:");
                                System.out.println("CLOCK: " + mensagemEleicao.getClockMensagem());
                                System.out.println("Destinatário: " + mensagemEleicao.getProcessoDestinatario());
                                System.out.println("Conteudo: " + mensagemEleicao.getConteudoMensagem());
                                System.out.println("------------------------------------");

                                System.out.println("\nAguardando confirmação de recebimento da Eleição do : " + conexaoProcesso.getNomeProcesso());

                                Mensagem respostaMensagemEleicao = (Mensagem) conexaoProcesso.getObjectInputStream().readObject();

                                System.out.println("\n------------------------------------");
                                System.out.println("Resposta da Eleição Recebida:");
                                System.out.println("Remetente: " + respostaMensagemEleicao.getProcessoRemetente());
                                System.out.println("Conteudo: " + respostaMensagemEleicao.getConteudoMensagem());
                                System.out.println("------------------------------------");
                                break;
                            } else {
                                System.out.println("O processo informado como destino não foi encontrado!");
                            }
                        } catch (java.net.SocketTimeoutException err) {
                            System.err.println("A mensagem não foi recebida");
                        } catch (ClassNotFoundException | IOException ex) {
                            System.err.println("A mensagem de eleição não foi recebida pelo processo: " + conexao.getNomeProcesso());
                        }
                    }
                }
            }
        }
    }
}

