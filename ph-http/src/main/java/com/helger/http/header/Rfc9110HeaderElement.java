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

import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.CheckForSigned;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;

/**
 * A single element of an HTTP header value list, consisting of a value and optional parameters (RFC
 * 9110, sections 5.6.1 and 5.6.6), as used e.g. in the "Accept*" headers:
 *
 * <pre>
 * element    = value parameters
 * parameters = *( OWS ";" OWS [ parameter ] )
 * </pre>
 *
 * Created by {@link Rfc9110HeaderValueParser}.
 *
 * @author Philip Helger
 * @since 12.9.5
 */
@Immutable
public final class Rfc9110HeaderElement
{
  private final String m_sValue;
  private final ICommonsList <Rfc9110HeaderParameter> m_aParameters;

  /**
   * Constructor
   *
   * @param sValue
   *        The trimmed value before the first parameter. May not be <code>null</code> but may be
   *        empty (e.g. for "<code>;q=0.5</code>").
   * @param aParameters
   *        The parameters in the order of occurrence. May not be <code>null</code>.
   */
  public Rfc9110HeaderElement (@NonNull final String sValue, @NonNull final List <Rfc9110HeaderParameter> aParameters)
  {
    ValueEnforcer.notNull (sValue, "Value");
    ValueEnforcer.notNullNoNullValue (aParameters, "Parameters");
    m_sValue = sValue;
    m_aParameters = new CommonsArrayList <> (aParameters);
  }

  /**
   * @return The trimmed value before the first parameter. Never <code>null</code> but maybe empty.
   */
  @NonNull
  public String getValue ()
  {
    return m_sValue;
  }

  /**
   * @return <code>true</code> if the value is not empty.
   */
  public boolean hasValue ()
  {
    return !m_sValue.isEmpty ();
  }

  /**
   * @return The number of parameters. Always &ge; 0.
   */
  @Nonnegative
  public int getParameterCount ()
  {
    return m_aParameters.size ();
  }

  /**
   * @return <code>true</code> if at least one parameter is present.
   */
  public boolean hasParameters ()
  {
    return m_aParameters.isNotEmpty ();
  }

  /**
   * @return A copy of all parameters in the order of occurrence. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <Rfc9110HeaderParameter> getAllParameters ()
  {
    return m_aParameters.getClone ();
  }

  /**
   * Get the index of the first parameter with the provided name, ignoring case.
   *
   * @param sName
   *        The parameter name to search. May be <code>null</code>.
   * @return -1 if no such parameter is present.
   */
  @CheckForSigned
  public int getFirstParameterIndex (@Nullable final String sName)
  {
    for (int i = 0; i < m_aParameters.size (); ++i)
      if (m_aParameters.get (i).hasName (sName))
        return i;
    return -1;
  }

  /**
   * Get the value of the first parameter with the provided name, ignoring case.
   *
   * @param sName
   *        The parameter name to search. May be <code>null</code>.
   * @return <code>null</code> if no such parameter is present.
   */
  @Nullable
  public String getFirstParameterValue (@Nullable final String sName)
  {
    final int nIndex = getFirstParameterIndex (sName);
    return nIndex < 0 ? null : m_aParameters.get (nIndex).getValue ();
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final Rfc9110HeaderElement rhs = (Rfc9110HeaderElement) o;
    return m_sValue.equals (rhs.m_sValue) && m_aParameters.equals (rhs.m_aParameters);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_sValue).append (m_aParameters).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Value", m_sValue).append ("Parameters", m_aParameters).getToString ();
  }
}
