import config.ConfigReader;
import config.Configuration;
import handler.ServiceCheckerThread;
import handler.MulticastSender;
import handler.UnicastReceiver;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public class Main {
    public static void main(String[] args) throws IOException, NoSuchAlgorithmException {

        Configuration config = ConfigReader.getConfig(args[0]);// Lecture du fichier de configuration

        var multicastSending = new MulticastSender(config.multicastAddress(), config.multicastDelay(), config.multicastPort(), config.multicastInterface(), config.protocol(), config.unicastPort());
        multicastSending.startThread();

        UnicastReceiver lecteurNotifMD = new UnicastReceiver(config.unicastPort(), config);

        ServiceCheckerThread serviceChecker = new ServiceCheckerThread(multicastSending);

    }
}
