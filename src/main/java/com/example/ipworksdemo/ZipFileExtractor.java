package com.example.ipworksdemo;

import ipworkszip.*;

public final class ZipFileExtractor {
  public static void main(String[] args) throws Exception {
    String zipPath = args[0];
    String wantedName = args[1];
    String outDir = args[2];

    Zip zip = new Zip();
    String runtimeLicense = LicenseLoader.loadZipLicense();
    if (runtimeLicense != null && !runtimeLicense.isEmpty()) {
      zip.setRuntimeLicense(runtimeLicense);
    }
    zip.setArchiveFile(zipPath);
    zip.setOverwriteFiles(true);

    zip.addZipEventListener(new DefaultZipEventListener() {
      @Override
      public void beginFile(ZipBeginFileEvent e) {
        try {
          ZIPFile f = zip.getFiles().item(e.index);
          String base = new java.io.File(f.getDecompressedName()).getName();
          if (base.equalsIgnoreCase(wantedName)) {
            f.setDecompressedName(new java.io.File(outDir, wantedName).getPath());
          } else {
            e.skip = true; // ignore all others
          }
        } catch (IPWorksZipException ex) {
          e.skip = true;
        }
      }
    });

    zip.scan();
    zip.extractAll();
  }
}


