package com.example.ipworksdemo;

import ipworks.*;
import java.io.*;

public class TransferServer {
  public static void main(String[] args) throws Exception {
    int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
    String outputPath = args.length > 1 ? args[1] : null;

    TCPServer srv = new TCPServer();
    String runtimeLicense = LicenseLoader.loadRuntimeLicense();
    if (runtimeLicense != null && !runtimeLicense.isEmpty()) {
      srv.setRuntimeLicense(runtimeLicense);
    }
    srv.setLocalPort(port);
    srv.setDefaultSingleLineMode(false); // read raw bytes; do not strip line endings

    // Register event listener
    srv.addTCPServerEventListener(new DefaultTCPServerEventListener() {

      private OutputStream out;

      @Override
      public void connectionRequest(TCPServerConnectionRequestEvent e) {
        e.accept = true;
        System.out.println("ACCEPT: " + e.address + ":" + e.port);
        try {
          if (outputPath != null && out == null) {
            out = new BufferedOutputStream(new FileOutputStream(outputPath));
          }
        } catch (IOException ioex) {
          System.err.println("ERR: Cannot open output file: " + ioex.getMessage());
        }
      }

      @Override
      public void dataIn(TCPServerDataInEvent e) {
        try {
          if (outputPath != null) {
            // e.text is a byte[] in this API. Write raw bytes to file when specified.
            byte[] bytes = e.text != null ? e.text : new byte[0];
            if (bytes.length > 0 && out != null) {
              out.write(bytes);
            }
          } else {
            int count = e.text != null ? e.text.length : 0;
            System.out.println("IN[" + e.connectionId + "]: " + count + " bytes");
          }
        } catch (Exception ex) {
          System.err.println("ERR[" + e.connectionId + "]: " + ex.getMessage());
        }
      }

      @Override
      public void error(TCPServerErrorEvent e) {
        System.err.println("ERR[" + e.connectionId + "]: " + e.errorCode + " " + e.description);
      }

      @Override
      public void disconnected(TCPServerDisconnectedEvent e) {
        try {
          if (out != null) {
            out.flush();
            out.close();
            out = null;
            System.out.println("CLOSED: output stored");
          }
        } catch (IOException ioex) {
          System.err.println("ERR closing file: " + ioex.getMessage());
        }
      }
    });

    srv.startListening();
    System.out.println("Listening on 0.0.0.0:" + port + " …");
    // Keep the process alive
    Thread.currentThread().join();
  }
}