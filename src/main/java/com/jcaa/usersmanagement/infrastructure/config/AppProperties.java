package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

public final class AppProperties {
  private static final String PROPERTIES_FILE = "application.properties";

  private final Properties properties;
  private final boolean allowEnvOverrides;

  public AppProperties() {
    this(AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE), true);
  }

  // Package-private — test entry point: lee exclusivamente el stream inyectado
  AppProperties(final InputStream stream) {
    this(stream, false);
  }

  private AppProperties(final InputStream stream, final boolean allowEnvOverrides) {
    this.properties = doLoad(stream);
    this.allowEnvOverrides = allowEnvOverrides;
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  public String get(final String key) {
    if (allowEnvOverrides) {
      final String sysProp = System.getProperty(key);
      if (sysProp != null && !sysProp.isBlank()) {
        return sysProp.trim();
      }

      final String envKey = key.replace('.', '_').toUpperCase(Locale.ROOT);
      final String envValue = System.getenv(envKey);
      if (envValue != null && !envValue.isBlank()) {
        return envValue.trim();
      }
    }

    final String value = properties.getProperty(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}
