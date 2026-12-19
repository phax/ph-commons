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
package com.helger.datetime.expiration;

import java.time.LocalDateTime;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.state.EChange;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Default implementation of {@link IMutableExpirableWithReplacement}
 *
 * @author Philip Helger
 * @param <DATATYPE>
 *        The type of the object use for defining a replacement.
 */
@NotThreadSafe
public class ExpirableWithReplacement <DATATYPE> implements IMutableExpirableWithReplacement <DATATYPE>
{
  private LocalDateTime m_aExpirationDateTime;
  private DATATYPE m_aReplacement;

  /**
   * Default constructor without expiration and without replacement.
   */
  public ExpirableWithReplacement ()
  {}

  /**
   * Constructor with an optional expiration date time and an optional replacement.
   *
   * @param aExpirationDateTime
   *        The expiration date time. May be <code>null</code>.
   * @param aReplacement
   *        The replacement object. May be <code>null</code>.
   */
  public ExpirableWithReplacement (@Nullable final LocalDateTime aExpirationDateTime,
                                   @Nullable final DATATYPE aReplacement)
  {
    m_aExpirationDateTime = aExpirationDateTime;
    m_aReplacement = aReplacement;
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public LocalDateTime getExpirationDateTime ()
  {
    return m_aExpirationDateTime;
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public EChange setExpirationDateTime (@Nullable final LocalDateTime aExpirationDateTime)
  {
    final Object aObj2 = m_aExpirationDateTime;
    if (EqualsHelper.equals (aExpirationDateTime, aObj2))
      return EChange.UNCHANGED;
    m_aExpirationDateTime = aExpirationDateTime;
    return EChange.CHANGED;
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public DATATYPE getReplacement ()
  {
    return m_aReplacement;
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public EChange setReplacement (@Nullable final DATATYPE aReplacement)
  {
    final Object aObj2 = m_aReplacement;
    if (EqualsHelper.equals (aReplacement, aObj2))
      return EChange.UNCHANGED;
    m_aReplacement = aReplacement;
    return EChange.CHANGED;
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final ExpirableWithReplacement <?> rhs = (ExpirableWithReplacement <?>) o;
    final Object aObj1 = m_aExpirationDateTime;
    final Object aObj11 = m_aReplacement;
    return EqualsHelper.equals (aObj1, rhs.m_aExpirationDateTime) && EqualsHelper.equals (aObj11, rhs.m_aReplacement);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_aExpirationDateTime).append (m_aReplacement).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("ExpirationDT", m_aExpirationDateTime)
                                       .append ("Replacement", m_aReplacement)
                                       .getToString ();
  }
}
