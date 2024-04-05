import Secutity.AES;
import client.UnicastHandler;
import config.ConfigBuilder;
import config.ConfigWriter;
import config.Configuration;
import handler.multicast.MulticastHandler;
import handler.task.Task;
import handler.worker.Worker;

import javax.crypto.Cipher;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;


public class Monitor {
    public static void main(String[] args) throws IOException {

        System.setProperty("javax.net.ssl.keyStore", "star2.labo24.swilabus.com.p12");
        System.setProperty("javax.net.ssl.keyStorePassword", "labo24");
        System.out.printf("Certificate expected here: %s\\%s\n", System.getProperty("user.dir"), System.getProperty("javax.net.ssl.keyStore"));
        Optional<Configuration> optionalConfiguration = ConfigBuilder.Build(args[0]);
        if (optionalConfiguration.isEmpty()) {
            System.out.println("La configuration n'est pas correcte.");
            return;
        }

        var configuration = optionalConfiguration.get();
        var unicastHandler = new UnicastHandler(configuration.clientPort());
        unicastHandler.startListening();

        BlockingQueue<Task> tasks = new LinkedBlockingQueue<>();
        var multicastHandler = new MulticastHandler(tasks, configuration.multicastAddress(), configuration.multicastPort(), configuration.multicastInterface(), new AES(configuration.aesKey()));
        new Thread(multicastHandler).start();

        var worker = new Worker(tasks);
        new Thread(worker).start();
        NetworkInterface networkInterface = NetworkInterface.getByName(configuration.multicastInterface());
        Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
        while (inetAddresses.hasMoreElements()) {
            InetAddress inetAddress = inetAddresses.nextElement();
            if (!inetAddress.isLoopbackAddress() && inetAddress.isSiteLocalAddress()) {
                System.out.println("IP Address: " + inetAddress.getHostAddress() + " Port : " + configuration.clientPort());
            }
        }
        ConfigWriter.clearAurls("src/main/resources/config.json");
    }
}
