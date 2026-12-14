package com.example.demo.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScaleConfigRequest {
    private int baudRate = 9600;
    private int dataBits = 8;
    private int stopBits = 1; // 1 = ONE_STOP_BIT, 2 = TWO_STOP_BITS
    private int parity = 0;   // 0 = NO_PARITY, 1 = ODD, 2 = EVEN
    private String portName = "COM1";
}
