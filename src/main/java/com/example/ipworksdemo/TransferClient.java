package com.example.ipworksdemo;

import ipworks.TCPClient;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class TransferClient {
  public static void main(String[] args) throws Exception {
    String host = args.length > 0 ? args[0] : "127.0.0.1";
    int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
    String filePath = args.length > 2 ? args[2] : null;

    TCPClient c = new TCPClient();
    String runtimeLicense = LicenseLoader.loadRuntimeLicense();
    if (runtimeLicense != null && !runtimeLicense.isEmpty()) {
      c.setRuntimeLicense(runtimeLicense);
    }
    try {

      c.connectTo(host, port);
      c.setTimeout(60); // avoid WOULDBLOCK in loops

      if (filePath != null) {
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(filePath))) {
          byte[] buffer = new byte[8192];
          int read;
          while ((read = bis.read(buffer)) != -1) {
            c.sendBytes(Arrays.copyOf(buffer, read));
          }
        }
      } else {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
          for (String line; (line = br.readLine()) != null; ) {
            c.sendLine(line); // sends "line\r\n"
          }
        }
      }

    } finally {
      if (c.isConnected()) c.disconnect();
    }
  }
}