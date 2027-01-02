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
package com.helger.http.basicauth;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.builder.IBuilder;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.http.RFC1945Helper;

/**
 * Builder for creating HTTP Basic Authentication server challenge header values.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class BasicAuthServerBuilder implements IBuilder <String>
{
  private String m_sRealm;

  /**
   * Default constructor.
   */
  public BasicAuthServerBuilder ()
  {}

  /**
   * @return The currently set realm. May be <code>null</code> if not yet set.
   */
  @Nullable
  public String getRealm ()
  {
    return m_sRealm;
  }

  /**
   * Set the realm to be used.
   *
   * @param sRealm
   *        The realm to be used. May not be <code>null</code> and should not be empty.
   * @return this
   * @since 12.9.5
   */
  @NonNull
  public BasicAuthServerBuilder realm (@NonNull final String sRealm)
  {
    ValueEnforcer.isTrue (RFC1945Helper.isQuotedTextContent (sRealm), () -> "Realm is invalid: " + sRealm);

    m_sRealm = sRealm;
    return this;
  }

  /**
   * @param sRealm
   *        The realm to be used. May not be <code>null</code> and should not be empty.
   * @return this
   * @deprecated Use {@link #realm(String)} instead
   */
  @Deprecated (forRemoval = true, since = "12.9.5")
  @NonNull
  public BasicAuthServerBuilder setRealm (@NonNull final String sRealm)
  {
    return realm (sRealm);
  }

  /**
   * @return <code>true</code> if this builder has all required fields set (i.e. the realm is not
   *         <code>null</code>), <code>false</code> otherwise.
   */
  public boolean isValid ()
  {
    return m_sRealm != null;
  }

  /**
   * Build the HTTP Basic Authentication server challenge header value string.
   *
   * @return The formatted Basic auth header value. Neither <code>null</code> nor empty.
   * @throws IllegalStateException
   *         if this builder is not valid (i.e. the realm has not been set).
   */
  @NonNull
  @Nonempty
  public String build ()
  {
    if (!isValid ())
      throw new IllegalStateException ("Built Basic auth is not valid!");
    final StringBuilder ret = new StringBuilder (HttpBasicAuth.HEADER_VALUE_PREFIX_BASIC);
    if (m_sRealm != null)
      ret.append (" realm=").append (RFC1945Helper.getQuotedTextString (m_sRealm));
    return ret.toString ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Realm", m_sRealm).getToString ();
  }
}
