package serviceManagement;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.interfaces.IAnalyzer;
import javax.mail.*;
import java.util.Properties;

import java.util.Map;

public class ServiceManager {
    private static final boolean COUNTER_MAIL = false;
    private static final boolean COUNTER_CONNECTION_TIME = true;

    //checker l'état du service (OK, ALARM, DOWN) et mettre à jour l'état du service
    public ServiceStates checkStatusService(Service service) {
        String host = null;
        int port = 0;
        String username = null;
        String password = null;
        ServiceStates state;
        System.out.println("Checking service: " + service.url());

        Properties properties = getProperties(service);

        IAnalyzer analyzer = Analyzer.getInstance();
        Map<String, String> groups = analyzer.getGroups(service.url());
        host = groups.get("Host");
        port = Integer.parseInt(groups.get("Port"));
        username = groups.get("Username");
        password = groups.get("Password");
        try {
            Session emailSession = Session.getDefaultInstance(properties, null);
            Store store = emailSession.getStore("imaps");
            if (COUNTER_MAIL) {
                store.connect(host, port, username + getUsernameCompleted(host), password);
                if (!nbMailValid(0, 10, store)) {
                    state = ServiceStates.ALARM;
                } else {
                    state = ServiceStates.OK;
                }
            } else if (COUNTER_CONNECTION_TIME) {
                long startTime = System.currentTimeMillis();
                store.connect(host, port, username + getUsernameCompleted(host), password);
                long endTime = System.currentTimeMillis();
                store.close();
                long connectionTime = endTime - startTime;
                if (connectionTime < service.min() || connectionTime > service.max()) {
                    state = ServiceStates.ALARM;
                } else {
                    state = ServiceStates.OK;
                }
            }
        } catch (NoSuchProviderException e) {
            e.printStackTrace();
            state = ServiceStates.DOWN;
        } catch (MessagingException e) {
            e.printStackTrace();
            state = ServiceStates.DOWN;
        }

        service.setState(state);
        return state;
    }

    private static Properties getProperties(Service service) {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        properties.put("mail.imap.connectiontimeout", service.min());
        properties.put("mail.imap.timeout", service.max());
        return properties;
    }

    private String getUsernameCompleted(String host){
        return switch (host) {
            case "imap-mail.outlook.com" -> "@outlook.be";
            case "imap.student.helmo.be" -> "@student.helmo.be";
            case "imap.sjb-liege.org" -> "@sjb-liege.org";
            default -> "@gmail.com";
        };
    }
    private boolean nbMailValid(int min, int max, Store store) throws MessagingException {
        return mailCounter(store) >= min && mailCounter(store) <= max;
    }
    private int mailCounter(Store store) throws MessagingException {
        int nbMail = 0;
        try{
            Folder mail = store.getFolder("INBOX");
            mail.open(Folder.READ_ONLY);
            mail.close();
        }catch (MessagingException e){
            e.printStackTrace();
        }
        return nbMail;
    }
}
