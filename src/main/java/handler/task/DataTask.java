package handler.task;

import be.helmo.reseau.builder.Builder;
import domain.UtilsInfo;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class DataTask implements Task {
    private final UtilsInfo utilsInfo;

    public DataTask(UtilsInfo unicastInfo) {
        this.utilsInfo = unicastInfo;
    }

    @Override
    public void execute() {
        try (Socket unicastSocket = new Socket(utilsInfo.address(), utilsInfo.port());
             PrintWriter out = new PrintWriter(unicastSocket.getOutputStream(), true)) {
//            var message = Builder.buildStatusOf();
            out.println("");
        } catch (IOException e) {
            System.out.println("Error connecting to source address: " + e.getMessage());
        }
    }
}
