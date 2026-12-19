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
package com.helger.xml.ls;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.Charset;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.ls.LSInput;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.UnsupportedOperation;
import com.helger.base.charset.CharsetHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IHasInputStream;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.io.resource.IReadableResource;

/**
 * Simple {@link LSInput} implementation.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class ResourceLSInput implements LSInput
{
  private final IHasInputStream m_aISP;
  private Charset m_aEncoding;
  private String m_sPublicId;
  private String m_sSystemId;
  private boolean m_bCertifiedText;
  private String m_sBaseURI;
  private String m_sStringData;

  /**
   * Constructor using a readable resource.
   *
   * @param aResource
   *        The readable resource to use. May not be <code>null</code>.
   */
  public ResourceLSInput (@NonNull final IReadableResource aResource)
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
  public ResourceLSInput (@NonNull final IHasInputStream aISP, @Nullable final String sSystemID)
  {
    ValueEnforcer.notNull (aISP, "InputStreamProvider");
    m_aISP = aISP;
    m_sSystemId = sSystemID;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getBaseURI ()
  {
    return m_sBaseURI;
  }

  /** {@inheritDoc} */
  public void setBaseURI (@Nullable final String sBaseURI)
  {
    m_sBaseURI = sBaseURI;
  }

  /**
   * @return The input stream provider. Never <code>null</code>.
   */
  @NonNull
  public IHasInputStream getInputStreamProvider ()
  {
    return m_aISP;
  }

  /** {@inheritDoc} */
  @NonNull
  public InputStream getByteStream ()
  {
    return m_aISP.getInputStream ();
  }

  /** {@inheritDoc} */
  @UnsupportedOperation
  public void setByteStream (final InputStream aByteStream)
  {
    throw new UnsupportedOperationException ();
  }

  /** {@inheritDoc} */
  public boolean getCertifiedText ()
  {
    return m_bCertifiedText;
  }

  /** {@inheritDoc} */
  public void setCertifiedText (final boolean bCertifiedText)
  {
    m_bCertifiedText = bCertifiedText;
  }

  /** {@inheritDoc} */
  @Nullable
  public Reader getCharacterStream ()
  {
    return null;
  }

  /** {@inheritDoc} */
  @UnsupportedOperation
  public void setCharacterStream (final Reader aCharacterStream)
  {
    throw new UnsupportedOperationException ();
  }

  /** {@inheritDoc} */
  @Nullable
  public String getEncoding ()
  {
    return m_aEncoding != null ? m_aEncoding.name () : null;
  }

  /** {@inheritDoc} */
  public void setEncoding (@Nullable final String sEncoding)
  {
    m_aEncoding = sEncoding == null ? null : CharsetHelper.getCharsetFromName (sEncoding);
  }

  /** {@inheritDoc} */
  @Nullable
  public String getPublicId ()
  {
    return m_sPublicId;
  }

  /** {@inheritDoc} */
  public void setPublicId (@Nullable final String sPublicId)
  {
    m_sPublicId = sPublicId;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getStringData ()
  {
    return m_sStringData;
  }

  /** {@inheritDoc} */
  public void setStringData (@Nullable final String sStringData)
  {
    m_sStringData = sStringData;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getSystemId ()
  {
    return m_sSystemId;
  }

  /** {@inheritDoc} */
  public void setSystemId (@Nullable final String sSystemId)
  {
    m_sSystemId = sSystemId;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("ISP", m_aISP)
                                       .appendIfNotNull ("Encoding", m_aEncoding)
                                       .appendIfNotNull ("PublicId", m_sPublicId)
                                       .appendIfNotNull ("SystemId", m_sSystemId)
                                       .append ("CertifiedText", m_bCertifiedText)
                                       .appendIfNotNull ("BaseURI", m_sBaseURI)
                                       .appendIfNotNull ("StringData", m_sStringData)
                                       .getToString ();
  }
}
