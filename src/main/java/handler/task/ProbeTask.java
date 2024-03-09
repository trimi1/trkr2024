package handler.task;

import domain.UtilsInfo;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ProbeTask implements Task {
    private final UtilsInfo utilsInfo;

    public ProbeTask(UtilsInfo utilsInfo) {
        this.utilsInfo = utilsInfo;
    }

    @Override
    public void execute() {
        String protocol = this.utilsInfo.protocol().toString().substring(0, 4).toLowerCase();

        try (Socket unicastSocket = new Socket(utilsInfo.address(), utilsInfo.port());
             PrintWriter out = new PrintWriter(unicastSocket.getOutputStream(), true)) {
            out.println("");
        } catch (IOException e) {
            System.out.println("Error connecting to source address: " + e.getMessage());
        }
    }
}
