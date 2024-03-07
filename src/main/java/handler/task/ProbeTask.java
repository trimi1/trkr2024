package handler.task;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ProbeTask implements Task {
    private final UnicastInfo unicastInfo;
    private final Protocol protocol;

    public ProbeTask(UnicastInfo unicastInfo, Protocol protocol) {
        this.unicastInfo = unicastInfo;
        this.protocol = protocol;
    }

    @Override
    public void execute() {
        String protocol = this.protocol.toString().substring(0, 4).toLowerCase();

        try (Socket unicastSocket = new Socket(unicastInfo.address(), unicastInfo.port());
             PrintWriter out = new PrintWriter(unicastSocket.getOutputStream(), true)) {
            out.println("");
        } catch (IOException e) {
            System.out.println("Error connecting to source address: " + e.getMessage());
        }
    }
}
