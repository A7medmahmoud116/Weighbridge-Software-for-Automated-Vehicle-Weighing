package com.example.demo.service.scale;

import com.example.demo.request.ScaleConfigRequest;
import com.fazecast.jSerialComm.SerialPort;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@Service
public class ScaleService {

    private ScaleConfigRequest config = new ScaleConfigRequest(); // default values

    public void updateConfig(ScaleConfigRequest newConfig) {
        this.config = newConfig;
    }

    public Long readWeight() {
        SerialPort comPort = SerialPort.getCommPort(config.getPortName());
        comPort.setBaudRate(config.getBaudRate());
        comPort.setNumDataBits(config.getDataBits());
        comPort.setParity(config.getParity());
        comPort.setNumStopBits(config.getStopBits());

        if (!comPort.openPort()) {
            System.err.println("Failed to open COM port: " + config.getPortName());
            return null;
        }

        try {
            OutputStream out = comPort.getOutputStream();
            out.write("W\r\n".getBytes());
            out.flush();

            InputStream in = comPort.getInputStream();
            StringBuilder result = new StringBuilder();
            long timeout = System.currentTimeMillis() + 2000;

            while (System.currentTimeMillis() < timeout) {
                if (in.available() > 0) {
                    byte[] buffer = new byte[in.available()];
                    int bytesRead = in.read(buffer);
                    if (bytesRead > 0) {
                        String received = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
                        System.out.println("[RAW DATA] " + received);
                        result.append(received);
                    }
                }
            }

            String raw = result.toString().trim();
            if (raw.isEmpty()) {
                return null; // no data received
            }

            // Extract only numeric part (including negative and decimal point)
            String numberOnly = raw.replaceAll("[^0-9.\\-]", "");

            if (numberOnly.isEmpty()) {
                return null; // no numeric data found
            }

            // If scale sends decimal values, round to nearest long
            Double value = Double.parseDouble(numberOnly);
            return value.longValue();

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return null;
        } finally {
            comPort.closePort();
        }
    }
}