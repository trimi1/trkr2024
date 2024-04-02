package serviceManagement;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.interfaces.IAnalyzer;
import javax.mail.*;
import java.util.Properties;

import java.util.Map;

public class ServiceManager {

    //checker l'état du service (OK, ALARM, DOWN) et mettre à jour l'état du service
    public ServiceStates checkStatusService(Service service) {
        System.out.println("Checking service: " + service.url());
        ServiceStates state;
        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        properties.put("mail.imap.connectiontimeout", service.min());
        properties.put("mail.imap.timeout", service.max());
        String host = null;
        int port = 0;
        String username = null;
        String password = null;

        IAnalyzer analyzer = Analyzer.getInstance();
        Map<String, String> groups = analyzer.getGroups(service.url());
        host = groups.get("Host");
        port = Integer.parseInt(groups.get("Port"));
        username = groups.get("Username");
        password = groups.get("Password");
        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
        try {
            Session emailSession = Session.getDefaultInstance(properties,null);
            Store store = emailSession.getStore("imaps");

            long startTime = System.currentTimeMillis();
            store.connect(host, port,username + getUsernameCompleted(host), password);
            //createConnection(service.url(), store);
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

    private String getUsernameCompleted(String host){
        String mail = null;
        switch (host){
            case "imap-relay.gmail.com":
                mail = "@gmail.com";
                break;
            case "imap-mail.outlook.com":
                mail = "@outlook.be";
                break;
            case "imap.student.helmo.be":
                mail = "@student.helmo.be";
                break;
            case "imap.sjb-liege.org":
                mail = "@sjb-liege.org";
                break;
            default :
                mail = "@student.helmo.be";
        }
        return mail;
    }
    /*private void createConnection(String url, Store store) {
        String host = null;
        int port = 0;
        String username = null;
        String password = null;

        IAnalyzer analyzer = Analyzer.getInstance();
        Map<String, String> groups = analyzer.getGroups(url);
        host = groups.get("Host");
        port = Integer.parseInt(groups.get("Port"));
        username = groups.get("Username");
        password = groups.get("Password");
        try {
            store.connect(host, port, username, password);
            store.close();
        } catch (NoSuchProviderException e) {
            e.printStackTrace();
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }*/
}
