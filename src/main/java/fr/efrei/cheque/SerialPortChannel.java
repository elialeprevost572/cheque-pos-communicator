package fr.efrei.cheque;

import com.fazecast.jSerialComm.SerialPort;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Implémentation de production de {@link PosChannel} basée sur jSerialComm.
 * Non testée unitairement : dépend du matériel.
 */
public class SerialPortChannel implements PosChannel {

    private final SerialPort port;

    public SerialPortChannel(String portName, int baudRate, int timeoutMs) {
        this.port = SerialPort.getCommPort(portName);
        this.port.setBaudRate(baudRate);
        this.port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, timeoutMs, timeoutMs);
    }

    @Override
    public boolean open() {
        return port.openPort();
    }

    @Override
    public void write(byte[] data) throws IOException {
        OutputStream out = port.getOutputStream();
        out.write(data);
        out.flush();
    }

    @Override
    public int read() throws IOException {
        InputStream in = port.getInputStream();
        return in.read();
    }

    @Override
    public void close() {
        port.closePort();
    }
}
