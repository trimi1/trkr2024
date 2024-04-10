package handler;

import serviceManagement.ServiceManager;
import serviceManagement.ServiceStates;
import serviceManagement.Services;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServiceCheckerThread implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceCheckerThread.class);
    private final MulticastHandler multicastHandler;
    private final ServiceManager serviceManager;

    public ServiceCheckerThread(MulticastHandler multicastHandler) {
        this.multicastHandler = multicastHandler;
        this.serviceManager = new ServiceManager();
    }

//    @Override
//    public void run() {
//        AtomicBoolean changed = new AtomicBoolean(false);
//        while (!Thread.interrupted()) {
//            try {
//                LOGGER.info("- - - - - Checking services... - - - - -");
//                Services.getAllServices().forEach((id, service) -> {
//                    ServiceStates oldStatus = service.getState();
//                    ServiceStates newStatus = serviceManager.checkStatusService(service);
//                    if (!oldStatus.equals(newStatus)) {
//                        changed.set(true);
//                    }
//                });
//                if(changed.get()) {
//                    try {
//                        sendDataMessage();
//                    } catch (IOException e) {
//                        LOGGER.error("Error sending data message", e);
//                    }
//                    changed.set(false);
//                }
//                Thread.sleep(Services.getFrequency() * 1000L);
//            } catch (InterruptedException e) {
//                LOGGER.error("ServiceHandler interrupted", e);
//            }
//        }
//    }
//
//
//    synchronized public void sendDataMessage() throws IOException {
//        multicastHandler.sendDataMessage();
//    }
@Override
public void run() {
    AtomicBoolean changed = new AtomicBoolean(false);
    while (!Thread.interrupted()) {
        try {
            LOGGER.info("- - - - Checking services... - - - - -");
            checkServices(changed);
            if(changed.get()) {
                sendDataMessage();
                changed.set(false);
            }
            Thread.sleep(Services.getFrequency() * 1000L);
        } catch (InterruptedException e) {
            LOGGER.error("ServiceHandler interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
}

    private void checkServices(AtomicBoolean changed) {
        Services.getAllServices().forEach((id, service) -> {
            ServiceStates oldStatus = service.getState();
            ServiceStates newStatus = serviceManager.checkStatusService(service);
            if (!oldStatus.equals(newStatus)) {
                changed.set(true);
            }
        });
    }

    synchronized public void sendDataMessage() {
        try {
            multicastHandler.sendDataMessage();
        } catch (IOException e) {
            LOGGER.error("Error sending data message", e);
        }
    }

    public void startThread() {
        (new Thread(this)).start();
    }
}