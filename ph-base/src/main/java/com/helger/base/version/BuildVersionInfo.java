/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.base.version;

import java.io.InputStream;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.Immutable;
import com.helger.base.classloader.ClassLoaderHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.rt.NonBlockingProperties;
import com.helger.base.rt.PropertiesHelper;
import com.helger.base.tostring.ToStringGenerator;

/**
 * The build version and build timestamp of a library, read from a Maven filtered properties file
 * with the keys {@value #PROPERTY_VERSION} and {@value #PROPERTY_TIMESTAMP}, e.g.
 *
 * <pre>
 * version=${project.version}
 * timestamp=${maven.build.timestamp}
 * </pre>
 *
 * It is meant to be used by the version constant classes of the libraries:
 *
 * <pre>
 * public static final String BUILD_VERSION;
 * public static final String BUILD_TIMESTAMP;
 *
 * static
 * {
 *   final BuildVersionInfo aInfo = BuildVersionInfo.readFromClassPath (CFooVersion.class, "foo-version.properties");
 *   BUILD_VERSION = aInfo.getVersion ();
 *   BUILD_TIMESTAMP = aInfo.getTimestamp ();
 * }
 * </pre>
 *
 * @author Philip Helger
 * @since 12.9.2
 */
@Immutable
public final class BuildVersionInfo
{
  /** The value used if the version or timestamp could not be read */
  public static final String UNDEFINED = "undefined";
  /** The properties key of the version */
  public static final String PROPERTY_VERSION = "version";
  /** The properties key of the build timestamp */
  public static final String PROPERTY_TIMESTAMP = "timestamp";

  private static final Logger LOGGER = LoggerFactory.getLogger (BuildVersionInfo.class);

  private final String m_sVersion;
  private final String m_sTimestamp;

  /**
   * Constructor
   *
   * @param sVersion
   *        The version. May not be <code>null</code>.
   * @param sTimestamp
   *        The build timestamp. May not be <code>null</code>.
   */
  public BuildVersionInfo (@NonNull final String sVersion, @NonNull final String sTimestamp)
  {
    ValueEnforcer.notNull (sVersion, "Version");
    ValueEnforcer.notNull (sTimestamp, "Timestamp");
    m_sVersion = sVersion;
    m_sTimestamp = sTimestamp;
  }

  /**
   * @return The version as contained in the properties file, or {@link #UNDEFINED}. Never
   *         <code>null</code>.
   */
  @NonNull
  public String getVersion ()
  {
    return m_sVersion;
  }

  /**
   * @return The build timestamp as contained in the properties file, or {@link #UNDEFINED}. Never
   *         <code>null</code>.
   */
  @NonNull
  public String getTimestamp ()
  {
    return m_sTimestamp;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Version", m_sVersion).append ("Timestamp", m_sTimestamp).getToString ();
  }

  /**
   * Read the version information from a properties file in the class path. If the file or one of
   * the keys is missing, an error is logged and {@link #UNDEFINED} is used as the value.
   *
   * @param aClass
   *        The class whose class loader is used to resolve the properties file. Usually the
   *        version constant class itself. May not be <code>null</code>.
   * @param sPath
   *        The class path of the properties file, e.g. <code>"ph-commons-version.properties"</code>.
   *        May neither be <code>null</code> nor empty.
   * @return The version information and never <code>null</code>.
   */
  @NonNull
  public static BuildVersionInfo readFromClassPath (@NonNull final Class <?> aClass,
                                                    @NonNull @Nonempty final String sPath)
  {
    ValueEnforcer.notNull (aClass, "Class");
    ValueEnforcer.notEmpty (sPath, "Path");

    String sVersion = null;
    String sTimestamp = null;
    final ClassLoader aClassLoader = aClass.getClassLoader ();
    final InputStream aIS = aClassLoader == null ? null : ClassLoaderHelper.getResourceAsStream (aClassLoader, sPath);
    final NonBlockingProperties aProps = aIS == null ? null : PropertiesHelper.loadProperties (aIS);
    if (aProps != null)
    {
      sVersion = aProps.get (PROPERTY_VERSION);
      sTimestamp = aProps.get (PROPERTY_TIMESTAMP);
    }
    if (sVersion == null)
    {
      sVersion = UNDEFINED;
      LOGGER.error ("Failed to load the version number from '" +
                    sPath +
                    "' for " +
                    aClass.getName () +
                    ". If that happens during development, please rebuild the project.");
    }
    if (sTimestamp == null)
    {
      sTimestamp = UNDEFINED;
      LOGGER.error ("Failed to load the build timestamp from '" +
                    sPath +
                    "' for " +
                    aClass.getName () +
                    ". If that happens during development, please rebuild the project.");
    }
    return new BuildVersionInfo (sVersion, sTimestamp);
  }
}
