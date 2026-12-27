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
package com.helger.http.header;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.http.RFC7230Helper;

/**
 * A single parameter of an HTTP header element according to RFC 9110, section 5.6.6:
 *
 * <pre>
 * parameter       = parameter-name "=" parameter-value
 * parameter-name  = token
 * parameter-value = ( token / quoted-string )
 * </pre>
 *
 * The value is stored unquoted. Parameter names are case-insensitive, but the name is stored as
 * provided.
 *
 * @author Philip Helger
 * @since 12.9.5
 */
@Immutable
public final class Rfc9110HeaderParameter
{
  private final String m_sName;
  private final String m_sValue;

  /**
   * Constructor
   *
   * @param sName
   *        The parameter name. May neither be <code>null</code> nor empty and must be a valid
   *        token.
   * @param sValue
   *        The unquoted parameter value. May not be <code>null</code> but may be empty (from an
   *        empty quoted-string).
   */
  public Rfc9110HeaderParameter (@NonNull @Nonempty final String sName, @NonNull final String sValue)
  {
    ValueEnforcer.isTrue ( () -> RFC7230Helper.isValidToken (sName), "Name must be a valid token");
    ValueEnforcer.notNull (sValue, "Value");
    m_sName = sName;
    m_sValue = sValue;
  }

  /**
   * @return The parameter name as provided. Never <code>null</code> nor empty.
   */
  @NonNull
  @Nonempty
  public String getName ()
  {
    return m_sName;
  }

  /**
   * Check if this parameter has the provided name, ignoring case.
   *
   * @param sName
   *        The name to check. May be <code>null</code>.
   * @return <code>true</code> if the names are equal ignoring case.
   */
  public boolean hasName (@Nullable final String sName)
  {
    return m_sName.equalsIgnoreCase (sName);
  }

  /**
   * @return The unquoted parameter value. Never <code>null</code> but maybe empty.
   */
  @NonNull
  public String getValue ()
  {
    return m_sValue;
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final Rfc9110HeaderParameter rhs = (Rfc9110HeaderParameter) o;
    return m_sName.equals (rhs.m_sName) && m_sValue.equals (rhs.m_sValue);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_sName).append (m_sValue).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Name", m_sName).append ("Value", m_sValue).getToString ();
  }
}
