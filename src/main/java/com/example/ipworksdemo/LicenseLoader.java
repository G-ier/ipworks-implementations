package com.example.ipworksdemo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;

/**
 * License resolution helpers.
 *
 * Load runtime licenses from multiple sources in priority order:
 * 1) Java system property
 * 2) Environment variable
 * 3) .env files in project root or working dir: .env, .env.local
 * 4) Java properties on classpath
 */
public final class LicenseLoader {
  private static final String[] ENV_FILE_CANDIDATES = new String[] { ".env", ".env.local" };

  // IPWorks (TCP, HTTP, SSH, etc.)
  private static final String[] ENV_KEYS_IPWORKS = new String[] {
    // Prefer generic LICENSE key when present per request
    "LICENSE",
    // Existing keys supported previously
    "IPWORKS_LICENSE",
    "IPWORKS_RUNTIME_LICENSE"
  };
  private static final String SYS_PROP_KEY_IPWORKS = "ipworks.license";
  private static final String CLASSPATH_PROPS_IPWORKS = "ipworks.properties";

  // IPWorks ZIP
  private static final String[] ENV_KEYS_ZIP = new String[] {
    // Prefer LICENSE_ZIP per request
    "LICENSE_ZIP",
    // Common alternate naming
    "IPWORKS_ZIP_LICENSE"
  };
  private static final String SYS_PROP_KEY_ZIP = "ipworkszip.license";
  private static final String CLASSPATH_PROPS_ZIP = "ipworkszip.properties";

  private LicenseLoader() { }

  /**
   * Load license for IPWorks components (HTTP, TCP, SSH, etc.).
   * Supports LICENSE, IPWORKS_LICENSE, IPWORKS_RUNTIME_LICENSE keys.
   */
  public static String loadIpworksLicense() {
    return loadLicense(SYS_PROP_KEY_IPWORKS, ENV_KEYS_IPWORKS, CLASSPATH_PROPS_IPWORKS, SYS_PROP_KEY_IPWORKS);
  }

  /**
   * Load license for IPWorks Zip components.
   * Supports LICENSE_ZIP, IPWORKS_ZIP_LICENSE keys.
   */
  public static String loadZipLicense() {
    return loadLicense(SYS_PROP_KEY_ZIP, ENV_KEYS_ZIP, CLASSPATH_PROPS_ZIP, SYS_PROP_KEY_ZIP);
  }

  /**
   * Backward-compatible alias used by older code paths for IPWorks license.
   */
  public static String loadRuntimeLicense() {
    return loadIpworksLicense();
  }

  private static String loadLicense(String sysPropKey, String[] envKeys, String classpathProps, String classpathPropKey) {
    // 1) java system property
    String value = System.getProperty(sysPropKey);
    if (isNonEmpty(value)) return value.trim();

    // 2) environment variables
    for (String key : envKeys) {
      value = System.getenv(key);
      if (isNonEmpty(value)) return value.trim();
    }

    // 3) .env files in CWD or project root
    value = loadFromDotEnvFiles(envKeys);
    if (isNonEmpty(value)) return value.trim();

    // 4) classpath properties
    value = loadFromClasspathProperties(classpathProps, classpathPropKey);
    if (isNonEmpty(value)) return value.trim();

    // 5) fallback to empty (caller should handle missing value)
    return "";
  }

  private static String loadFromDotEnvFiles(String[] keys) {
    // prefer working directory, then project root if running from target
    File cwd = new File(System.getProperty("user.dir", "."));
    String found = readEnvFileForKeys(cwd, keys);
    if (isNonEmpty(found)) return found;

    // if executed from target/, also try parent directory
    File parent = cwd.getParentFile();
    if (parent != null) {
      found = readEnvFileForKeys(parent, keys);
      if (isNonEmpty(found)) return found;
    }
    return null;
  }

  private static String readEnvFileForKeys(File directory, String[] keys) {
    for (String name : ENV_FILE_CANDIDATES) {
      File f = new File(directory, name);
      if (!f.isFile()) continue;
      String v = readDotEnvFile(f, keys);
      if (isNonEmpty(v)) return v;
    }
    return null;
  }

  private static String readDotEnvFile(File file, String[] keys) {
    try (BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
      String line;
      while ((line = br.readLine()) != null) {
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
        int eq = trimmed.indexOf('=');
        if (eq <= 0) continue;
        String key = trimmed.substring(0, eq).trim();
        String val = trimmed.substring(eq + 1).trim();
        val = stripQuotes(val);
        for (String k : keys) {
          if (k.equalsIgnoreCase(key)) {
            if (isNonEmpty(val)) return val;
          }
        }
      }
    } catch (IOException ignore) { }
    return null;
  }

  private static String loadFromClasspathProperties(String propsFile, String propKey) {
    try (InputStream in = LicenseLoader.class.getClassLoader().getResourceAsStream(propsFile)) {
      if (in == null) return null;
      Properties p = new Properties();
      p.load(in);
      String v = p.getProperty(propKey);
      if (isNonEmpty(v)) return v;
    } catch (IOException ignore) { }
    return null;
  }

  private static boolean isNonEmpty(String s) {
    return s != null && !s.trim().isEmpty();
  }

  private static String stripQuotes(String s) {
    if (s == null) return null;
    if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
      return s.substring(1, s.length() - 1);
    }
    return s;
  }
}


