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
package com.helger.url.codec;

import java.nio.charset.Charset;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.codec.IDecoder;
import com.helger.base.codec.impl.RFC3986Codec;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Decoder for URL parameters
 *
 * @author Philip Helger
 */
@Immutable
public class URLParameterDecoder implements IDecoder <String, String>
{
  private static final RFC3986Codec LENIENT_CODEC = new RFC3986Codec ().setLenient (true);

  private final Charset m_aCharset;
  private final boolean m_bLenient;

  /**
   * Constructor with a specific charset.
   *
   * @param aCharset
   *        The charset to use for decoding. May not be <code>null</code>.
   */
  public URLParameterDecoder (@NonNull final Charset aCharset)
  {
    this (aCharset, RFC3986Codec.DEFAULT_LENIENT);
  }

  /**
   * Constructor with a specific charset and decoding mode.
   *
   * @param aCharset
   *        The charset to use for decoding. May not be <code>null</code>.
   * @param bLenient
   *        Whether to keep malformed percent escapes while decoding valid escapes.
   */
  public URLParameterDecoder (@NonNull final Charset aCharset, final boolean bLenient)
  {
    m_aCharset = ValueEnforcer.notNull (aCharset, "Charset");
    m_bLenient = bLenient;
  }

  /**
   * @return The charset passed in the constructor. Never <code>null</code>.
   * @since 9.4.1
   */
  @NonNull
  public final Charset getCharset ()
  {
    return m_aCharset;
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public String getDecoded (@Nullable final String sInput)
  {
    if (sInput == null)
      return null;

    if (m_bLenient)
    {
      // Will not throw a DecodeException
      return LENIENT_CODEC.getDecodedAsString (sInput, m_aCharset);
    }
    return URLCoder.urlDecodeOrNull (sInput, m_aCharset);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Charset", m_aCharset).append ("Lenient", m_bLenient).getToString ();
  }
}
