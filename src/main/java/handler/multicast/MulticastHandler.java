package handler.multicast;

import Secutity.AES;
import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.interfaces.IAnalyzer;
import domain.Protocol;
import domain.UtilsInfo;
import handler.task.DataTask;
import handler.task.ProbeTask;
import handler.task.Task;

import java.io.IOException;
import java.net.*;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;

public class MulticastHandler implements Runnable {
    private final BlockingQueue<Task> tasks;
    private final MulticastSocket socket;
    private final InetSocketAddress groupAddress;
    private final NetworkInterface networkInterface;
    private final IAnalyzer analyzer;
    private final String configFilePath;
    private final AES aes;

    public MulticastHandler(BlockingQueue<Task> tasks, String multicastAddress, int multicastPort, String multicastInterface, String configFilePath, AES aes) throws IOException {
        this.tasks = tasks;
        this.groupAddress = new InetSocketAddress(multicastAddress, multicastPort);
        this.networkInterface = NetworkInterface.getByName(multicastInterface);
        this.socket = new MulticastSocket(multicastPort);
        this.socket.setNetworkInterface(this.networkInterface);
        this.socket.joinGroup(groupAddress, this.networkInterface);
        this.analyzer = Analyzer.getInstance();
        this.configFilePath = configFilePath;
        this.aes = aes;
    }

    @Override
    public void run() {
        try {
            while (!Thread.interrupted()) {
                try {
                    byte[] buffer = new byte[500];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    this.socket.receive(packet);
                    System.out.println("Message multicast recu :");
                    this.addTask(new String(packet.getData(), 0, packet.getLength()), packet.getAddress());
                } catch (IOException e) {
                    System.out.println("Ex :" + e.getMessage());
                }
            }
        } finally {
            if (this.socket != null) {
                try {
                    this.socket.leaveGroup(this.groupAddress, this.networkInterface);
                    this.socket.close();
                } catch (IOException e) {
                    System.out.println("Finally : " + e.getMessage());
                }
            }
        }
    }

    private void addTask(String receivedMessage, InetAddress sourceAddress) {
        if (sourceAddress == null) {
            return;
        }

        Map<String, String> groups = this.analyzer.getGroups(receivedMessage);
        Optional<Protocol> optionalProtocol = Protocol.fromString(groups.get("Protocol"));
        if (optionalProtocol.isEmpty()) {
            return;
        }

        Protocol protocol = optionalProtocol.get();
        int port = Integer.parseInt(groups.get("Port"));
        String type = groups.get("Type");
        System.out.println("Type : " + type);

        UtilsInfo utilsInfo = new UtilsInfo(protocol, sourceAddress, port);
        Task task = type.equalsIgnoreCase("PROBE") ? new ProbeTask(utilsInfo, aes, this.configFilePath) : new DataTask(utilsInfo, aes, this.configFilePath);
        this.tasks.add(task);
    }
}