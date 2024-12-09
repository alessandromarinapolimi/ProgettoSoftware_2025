package it.polimi.progettosoftware.server;

public class ConnectionUtil {
    public String host;
    public int port;
    public ConnectionUtil() {
        host = "localhost";
        port = 8001;
    }
    public void setHost(String host) {
        this.host = host;
    }
}