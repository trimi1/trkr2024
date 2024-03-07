package handler.task;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ProbeTask implements Task {
    private final UnicastInfo unicastInfo;

    public ProbeTask(UnicastInfo unicastInfo) {
        this.unicastInfo = unicastInfo;
    }

    @Override
    public void execute() {
        try (Socket unicastSocket = new Socket(unicastInfo.address(), unicastInfo.port());
             PrintWriter out = new PrintWriter(unicastSocket.getOutputStream(), true)) {
            out.println("");
        } catch (IOException e) {
            System.out.println("Error connecting to source address: " + e.getMessage());
        }
    }
}
