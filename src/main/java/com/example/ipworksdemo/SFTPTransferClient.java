package com.example.ipworksdemo;

import ipworksssh.*;

public class SFTPTransferClient {
  public static void main(String[] args) throws Exception {
    SFTPClient sftp = new SFTPClient();
    String runtimeLicense = LicenseLoader.loadRuntimeLicense();
    if (runtimeLicense != null && !runtimeLicense.isEmpty()) {
      sftp.setRuntimeLicense(runtimeLicense);
    }
    sftp.setSSHHost("host.example.com");
    sftp.setSSHPort(22);
    sftp.setSSHUser("user");
    sftp.setSSHPassword("pass");
    // Accept host key automatically (testing only). Use event to persist/verify in production.
    sftp.addSFTPClientEventListener(new DefaultSFTPClientEventListener() {
      @Override
      public void SSHServerAuthentication(SFTPClientSSHServerAuthenticationEvent e) {
        e.accept = true; // testing only
      }
    });

    sftp.SSHLogon("host.example.com", 22);
    sftp.changeRemotePath("/var/data");         // change working directory
    sftp.listDirectory();                       // no-arg; results in DirList
    for (int i = 0; i < sftp.getDirList().size(); i++) {
      System.out.println(sftp.getDirList().item(i).getFileName());
    }
    sftp.SSHLogoff();
  }
}
