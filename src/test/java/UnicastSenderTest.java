import be.helmo.reseau.builder.Builder;
import security.AES;
import security.IAES;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

public class UnicastSenderTest {
    public static void main(String[] args) {
        System.out.println("UnicastSender started...");
        try {
            String receiverHost = "localhost";
            int receiverPort = 60000;
            //test message
            String message = Builder.buildSetup(20,
                    List.of("imap1!imap://username:password@imap.example.com/:993!10!5000"));
            System.out.println("Message to send: " + message);
            byte[] messageSecret = encryptMesssage(message);
            String mm = new String(messageSecret, StandardCharsets.UTF_8);
            System.out.println("MessageSecret to send1: " + mm);
            try (Socket socket = new Socket(receiverHost, receiverPort);
                 OutputStream outputStream = socket.getOutputStream()){
                outputStream.write(messageSecret);
            }
            String message2 = Builder.buildStatusOf("imap1");
            System.out.println("Message to send: " + message2);
            messageSecret = encryptMesssage(message);
            String mm2 = new String(messageSecret, StandardCharsets.UTF_8);
            System.out.println("MessageSecret to send2: " + mm2);
            try (Socket socket = new Socket(receiverHost, receiverPort);
                 OutputStream outputStream = socket.getOutputStream()){
                outputStream.write(messageSecret);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static byte[] encryptMesssage(String messageSecret) throws Exception {
        IAES aes = new AES();
        byte[] key = Base64.getDecoder().decode("EPCtxxGqG1HUvD1LWaAbjLp+iU57QoKtcwn/yX8yM0g=");
        SecretKey secretKey = new SecretKeySpec(key, "AES");
        byte[] associatedData = "ProtocolVersion1".getBytes(StandardCharsets.UTF_8);
        return aes.encrypt(messageSecret, secretKey, associatedData);
    }
}