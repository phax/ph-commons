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
import com.helger.base.codec.IEncoder;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Encoder for URLs
 *
 * @author Philip Helger
 */
@Immutable
public class URLParameterEncoder implements IEncoder <String, String>
{
  private final Charset m_aCharset;

  /**
   * Constructor with a specific charset.
   *
   * @param aCharset
   *        The charset to use for encoding. May not be <code>null</code>.
   */
  public URLParameterEncoder (@NonNull final Charset aCharset)
  {
    m_aCharset = ValueEnforcer.notNull (aCharset, "Charset");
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
  public String getEncoded (@Nullable final String sInput)
  {
    return sInput == null ? null : URLCoder.urlEncode (sInput, m_aCharset);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Charset", m_aCharset).getToString ();
  }
}
