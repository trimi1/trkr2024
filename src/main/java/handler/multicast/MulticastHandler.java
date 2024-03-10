package handler.multicast;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.interfaces.IAnalyzer;
import domain.Protocol;
import domain.UtilsInfo;
import handler.task.*;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MulticastHandler implements Runnable {
    private final BlockingQueue<Task> tasks;
    private final String multicastAdress;
    private final int multicastPort;
    private final String multicastInterface;

    //configuration.multicastAdress(), configuration.multicastPort(), configuration.multicastInterface());
    public MulticastHandler(BlockingQueue<Task> tasks, String multicastAdress, int multicastPort, String multicastInterface) {
        this.tasks = tasks;
        this.multicastAdress = multicastAdress;
        this.multicastPort = multicastPort;
        this.multicastInterface = multicastInterface;
    }

    @Override
    public void run() {
        System.out.println("MulticastHandler is now listening...");
        while (true) {
            try {
                InetAddress mcastaddr = InetAddress.getByName(multicastAdress);
                NetworkInterface netIf = NetworkInterface.getByName(multicastInterface);
                MulticastSocket s = new MulticastSocket(multicastPort);
                s.setNetworkInterface(netIf);
                s.joinGroup(new InetSocketAddress(mcastaddr, 0), netIf);
                byte[] buffer = new byte[100];
                DatagramPacket messageIn = new DatagramPacket(buffer, buffer.length);

                s.receive(messageIn);
                System.out.println("MONITOR : Received message from " + messageIn.getAddress() + " : " + messageIn.getPort() + " : " + new String(messageIn.getData(), 0, messageIn.getLength(), StandardCharsets.UTF_8).trim());
                String receivedMessage = new String(messageIn.getData(), 0, messageIn.getLength(), StandardCharsets.UTF_8).trim();
                createAndAddTask(receivedMessage, mcastaddr);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void createAndAddTask(String receivedMessage, InetAddress address) {
        var optionalRegex = Analyzer.getInstance().getRegex(receivedMessage);

        if (!optionalRegex.isEmpty()) {
            var regex = optionalRegex.get();
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(receivedMessage);

            String protocolName = matcher.group("Protocol");
            int port = Integer.parseInt(matcher.group("Port"));

            Protocol protocol = Protocol.fromString(protocolName);
            if (protocol != null) {
                UtilsInfo utilsInfo = new UtilsInfo(protocol, address, port);
                Task task;
                if (protocol == Protocol.SNMP || protocol == Protocol.HTTPS) {
                    task = new ProbeTask(utilsInfo);
                } else {
                    task = new DataTask(utilsInfo);
                }

                tasks.add(task);
            } else {
                System.out.println("Invalid protocol: " + protocolName);
            }
        } else {
            System.out.println("No regex found for message: " + receivedMessage);
        }
    }
}