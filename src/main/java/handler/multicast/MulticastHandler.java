package handler.multicast;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.interfaces.IAnalyzer;
import domain.Protocol;
import domain.UtilsInfo;
import handler.task.*;

import java.io.IOException;
import java.net.*;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MulticastHandler implements Runnable {
    private final BlockingQueue<Task> tasks;
    private final MulticastSocket socket;
    private final InetSocketAddress groupAddress;
    private final InetAddress inetAddress;
    private final NetworkInterface networkInterface;
    private final byte[] buffer = new byte[100];
    private final DatagramPacket messageIn;
    private final IAnalyzer analyzer;

    public MulticastHandler(BlockingQueue<Task> tasks, String multicastAddress, int multicastPort, String multicastInterface) throws IOException {
        this.tasks = tasks;
        this.groupAddress = new InetSocketAddress(multicastAddress, multicastPort);
        this.inetAddress = InetAddress.getByName(multicastAddress);
        this.networkInterface = NetworkInterface.getByName(multicastInterface);
        this.socket = new MulticastSocket(multicastPort);
        this.socket.setNetworkInterface(this.networkInterface);
        this.socket.joinGroup(groupAddress, this.networkInterface);
        this.messageIn = new DatagramPacket(buffer, buffer.length);
        this.analyzer = Analyzer.getInstance();
    }

    @Override
    public void run() {
        System.out.println("MulticastHandler is now listening...");// Vous pouvez enlever ce print si vous voulez
        while (true) {
            try {
                this.socket.receive(this.messageIn);
                System.out.println("MONITOR : Received message from " + this.messageIn.getAddress() + " : " + this.messageIn.getPort() + " : " + new String(this.messageIn.getData(), 0, this.messageIn.getLength()));
                String receivedMessage = new String(this.messageIn.getData(), 0, this.messageIn.getLength());
                addTask(receivedMessage);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void addTask(String receivedMessage) {
        Map<String, String> groups = this.analyzer.getGroups(receivedMessage);
        Optional<Protocol> protocol = Protocol.fromString(groups.get("Protocol").toLowerCase());
        int port = Integer.parseInt(groups.get("Port"));
        String type = groups.get("Type");

        protocol.ifPresentOrElse(protocolName -> {
            UtilsInfo utilsInfo = new UtilsInfo(protocolName, this.inetAddress, port);
            Task task = type.equals("PROBE") ? new ProbeTask(utilsInfo) : new DataTask(utilsInfo);
            tasks.add(task);
            System.out.println("efzfezfez"+tasks.size());
        }, () -> System.out.println("Invalid protocol: " + protocol));
    }
}