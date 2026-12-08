package serviceManagement;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.interfaces.IAnalyzer;
import javax.mail.*;
import java.util.Properties;

import java.util.Map;

public class ServiceManager {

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
            default -> "@gmail.com";
        };
    }
}
