package handler.task;

import java.net.InetAddress;

public record UnicastInfo(InetAddress address, int port) {
}
