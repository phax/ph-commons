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
package com.helger.xml.sax;

import java.io.InputStream;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IHasInputStream;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.io.resource.IReadableResource;

/**
 * Special {@link InputSource} implementation that reads from {@link IReadableResource} or
 * {@link IHasInputStream} objects. The system ID of the stream source is automatically determined
 * from the resource or can be manually passed in.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class ReadableResourceSAXInputSource extends InputSource
{
  private static final Logger LOGGER = LoggerFactory.getLogger (ReadableResourceSAXInputSource.class);

  private final IHasInputStream m_aISP;

  /**
   * Constructor using a readable resource.
   *
   * @param aResource
   *        The readable resource. May not be <code>null</code>.
   */
  public ReadableResourceSAXInputSource (@NonNull final IReadableResource aResource)
  {
    this (aResource, aResource.getResourceID ());
  }

  /**
   * Constructor using an input stream provider and a system ID.
   *
   * @param aISP
   *        The input stream provider. May not be <code>null</code>.
   * @param sSystemID
   *        The system ID. May be <code>null</code>.
   */
  public ReadableResourceSAXInputSource (@NonNull final IHasInputStream aISP, @Nullable final String sSystemID)
  {
    ValueEnforcer.notNull (aISP, "InputStreamProvider");
    m_aISP = aISP;
    setSystemId (sSystemID);
  }

  /**
   * @return The input stream provider. Never <code>null</code>.
   */
  @NonNull
  public final IHasInputStream getInputStreamProvider ()
  {
    return m_aISP;
  }

  @Override
  public InputStream getByteStream ()
  {
    final InputStream aIS = m_aISP.getInputStream ();
    if (aIS == null)
      LOGGER.warn ("Failed to open input stream for " + m_aISP);
    return aIS;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Resource", m_aISP).append ("SystemID", getSystemId ()).getToString ();
  }
}
