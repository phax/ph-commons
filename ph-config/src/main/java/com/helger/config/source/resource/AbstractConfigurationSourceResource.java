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
package com.helger.config.source.resource;

import java.io.File;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.misc.ChangeNextMajorRelease;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.config.ConfigKeyHelper;
import com.helger.config.source.AbstractConfigurationSource;
import com.helger.config.source.EConfigSourceType;
import com.helger.config.source.IConfigurationSource;
import com.helger.io.resource.IReadableResource;

/**
 * Abstract implementation of {@link IConfigurationSource} for file based configuration sources.
 *
 * @author Philip Helger
 */
@Immutable
public abstract class AbstractConfigurationSourceResource extends AbstractConfigurationSource implements
                                                          IConfigurationSourceResource
{
  public static final EConfigSourceType CONFIG_SOURCE_TYPE = EConfigSourceType.RESOURCE;

  private static final Logger LOGGER = LoggerFactory.getLogger (AbstractConfigurationSourceResource.class);

  private final IReadableResource m_aRes;

  protected AbstractConfigurationSourceResource (final int nPriority, @NonNull final IReadableResource aRes)
  {
    super (CONFIG_SOURCE_TYPE, nPriority);
    ValueEnforcer.notNull (aRes, "Resource");
    m_aRes = aRes;

    final File aFile = aRes.getAsFile ();
    if (aFile != null)
    {
      if (aFile.isFile ())
      {
        if (!aFile.canRead ())
          LOGGER.warn ("The configuration file '" + aFile.getAbsolutePath () + "' exists, but is not readable");
      }
      else
      {
        // Non existing files are okay
        if (aFile.isDirectory ())
          LOGGER.warn ("The configuration file '" + aFile.getAbsolutePath () + "' exists, but is a directory");
      }
    }
  }

  /** {@inheritDoc} */
  @NonNull
  public final IReadableResource getResource ()
  {
    return m_aRes;
  }

  /**
   * Log a warning if a key read from the underlying resource is not a valid configuration key. The
   * warning is logged only once per key. See {@link ConfigKeyHelper#warnOnceOnInvalidKey(String, String)}.
   *
   * @param sKey
   *        The key read from the resource. May be <code>null</code>.
   * @since 12.9.2
   */
  @ChangeNextMajorRelease ("Reject invalid configuration keys")
  protected final void warnOnceOnInvalidKey (@Nullable final String sKey)
  {
    ConfigKeyHelper.warnOnceOnInvalidKey (sKey, "read from '" + m_aRes.getPath () + "'");
  }

  /**
   * Log a warning if a value read from the underlying resource is longer than
   * {@link ConfigKeyHelper#VALUE_MAX_LENGTH} characters. The warning is logged only once per key.
   * See {@link ConfigKeyHelper#warnOnceOnTooLongValue(String, String, String)}.
   *
   * @param sKey
   *        The key read from the resource. May be <code>null</code>.
   * @param sValue
   *        The value read from the resource. May be <code>null</code>.
   * @since 12.9.2
   */
  @ChangeNextMajorRelease ("Ignore configuration values that are too long")
  protected final void warnOnceOnTooLongValue (@Nullable final String sKey, @Nullable final String sValue)
  {
    ConfigKeyHelper.warnOnceOnTooLongValue (sKey, sValue, "read from '" + m_aRes.getPath () + "'");
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (!super.equals (o))
      return false;
    final AbstractConfigurationSourceResource rhs = (AbstractConfigurationSourceResource) o;
    return EqualsHelper.equals (m_aRes, rhs.m_aRes);
  }

  @Override
  public int hashCode ()
  {
    return HashCodeGenerator.getDerived (super.hashCode ()).append (m_aRes).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ()).append ("Resource", m_aRes).getToString ();
  }
}
