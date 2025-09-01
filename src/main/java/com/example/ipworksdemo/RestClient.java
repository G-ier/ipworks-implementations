package com.example.ipworksdemo;

import ipworks.HTTP;
import ipworks.JSON;
import ipworks.JSONEventListener;
import ipworks.JSONStartElementEvent;
import ipworks.JSONEndElementEvent;
import ipworks.JSONCharactersEvent;
import ipworks.DefaultJSONEventListener;
import ipworks.IPWorksException;
import java.nio.charset.StandardCharsets;
import java.util.TooManyListenersException;

public class RestClient {
  public static void main(String[] args) {
    try {
      // Step 1: Fetch JSON from endpoint
      HTTP http = new HTTP();
      String runtimeLicense = LicenseLoader.loadRuntimeLicense();
      System.out.println("Runtime license: " + runtimeLicense);
      if (runtimeLicense != null && !runtimeLicense.isEmpty()) {
        http.setRuntimeLicense(runtimeLicense);
      }
      http.get("https://dummyjson.com/products");
      String response = new String(http.getTransferredData(), StandardCharsets.UTF_8);

      // Step 2: Set up JSON parser
      JSON parser = new JSON();
      if (runtimeLicense != null && !runtimeLicense.isEmpty()) {
        parser.setRuntimeLicense(runtimeLicense);
      }
      final boolean[] inTitle = { false };
      parser.addJSONEventListener(new DefaultJSONEventListener() {
        @Override
        public void startElement(JSONStartElementEvent e) {
          if ("title".equals(e.element)) {
            inTitle[0] = true;
          }
        }

        @Override
        public void characters(JSONCharactersEvent e) {
          if (inTitle[0]) {
            System.out.println(e.text);
            inTitle[0] = false;
          }
        }

        @Override
        public void endElement(JSONEndElementEvent e) {
          if ("title".equals(e.element)) {
            inTitle[0] = false;
          }
        }
      });

      // Step 3: Feed the response into the parser
      parser.setInputData(response);
      parser.parse();

    } catch (IPWorksException | TooManyListenersException ex) {
      ex.printStackTrace();
    }
  }
}