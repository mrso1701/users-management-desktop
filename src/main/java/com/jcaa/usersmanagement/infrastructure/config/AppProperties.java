package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";

  private final Properties properties;
  private final boolean allowEnvOverride;

  public AppProperties() {
    this(AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE), true);
  }

  // Package-private: test entry point (reads strictly from the injected stream)
  AppProperties(final InputStream stream) {
    this(stream, false);
  }

  private AppProperties(final InputStream stream, final boolean allowEnvOverride) {
    this.properties = doLoad(stream);
    this.allowEnvOverride = allowEnvOverride;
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
    if (allowEnvOverride) {
      final String envKey = key.toUpperCase(Locale.ROOT).replace('.', '_');
      final String envValue = System.getenv(envKey);
      if (envValue != null && !envValue.isBlank()) {
        return envValue;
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
