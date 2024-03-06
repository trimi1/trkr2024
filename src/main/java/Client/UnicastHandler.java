package Client;

import be.helmo.reseau.analyzer.Analyzer;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class UnicastHandler implements Runnable {
    private DatagramSocket socket;
    private final int unicastPort;

    public UnicastHandler(int unicastPort) {
        this.unicastPort = unicastPort;
        startThread();
    }

    @Override
    public void run() {
        try {
            int MAX_LEN = 1000;
            socket = new DatagramSocket(unicastPort);
            byte[] buffer = new byte[MAX_LEN];
            DatagramPacket packet = new DatagramPacket(buffer, MAX_LEN);
            socket.receive(packet);
            String message = new String(buffer);
            analyzeMessage(message);
            System.out.println(message);
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }

    public void analyzeMessage(String message) {
        Analyzer analyzer = new Analyzer();
        int result = analyzer.analyze(message);
        switch (result) {
            case 0:
                //Réception d'un message d'ajout d'un service
                handleNewMon(message);
                break;
            case 2:
                //Réception d'un message pour lister les services actuellements monitorés
                handleListMon(message);
                break;
            case 4:
                //Réception d'un message pour demander l'état d'un service
                handleRequest(message);
                break;
        }

    }

    private void handleRequest(String message) {
        if (!message.matches(Analyzer.REQUEST_REGEX)) {
            return;
        }

    }

    private void handleListMon(String message) {
        if (!message.matches(Analyzer.LISTMON_REGEX)) {
            return;
        }
    }

    private void handleNewMon(String message) {
        if (!message.matches(Analyzer.NEWMON_REGEX)) {
            return;
        }

    }

    public void startThread() {
        (new Thread(this)).start();
    }
}
