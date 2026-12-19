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
package com.helger.text.format;

import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.string.StringHelper;
import com.helger.base.tostring.ToStringGenerator;

/**
 * A string formatter that ensures that a string has a minimum length by filling the remaining chars
 * with a custom character at the end (trailing).
 *
 * @author Philip Helger
 */
@Immutable
public final class FormatterMinLengthAddTrailing extends AbstractFormatterString
{
  private final int m_nMinLength;
  private final char m_cFill;

  /**
   * Constructor.
   *
   * @param nMinLength
   *        The minimum length of the resulting string. Must be &gt; 0.
   * @param cFill
   *        The character to use for filling at the end.
   */
  public FormatterMinLengthAddTrailing (@Nonnegative (zeroAllowed = false) final int nMinLength, final char cFill)
  {
    ValueEnforcer.isGT0 (nMinLength, "MinLength");
    m_nMinLength = nMinLength;
    m_cFill = cFill;
  }

  /**
   * @return The minimum length as specified in the constructor.
   */
  @Nonnegative
  public int getMinLength ()
  {
    return m_nMinLength;
  }

  /**
   * @return The fill character as specified in the constructor.
   */
  public char getFillChar ()
  {
    return m_cFill;
  }

  @Override
  public String apply (@Nullable final Object aValue)
  {
    final String s = getValueAsString (aValue);
    if (s.length () >= m_nMinLength)
      return s;
    return s + StringHelper.getRepeated (m_cFill, m_nMinLength - s.length ());
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final FormatterMinLengthAddTrailing rhs = (FormatterMinLengthAddTrailing) o;
    return m_nMinLength == rhs.m_nMinLength && m_cFill == rhs.m_cFill;
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_nMinLength).append (m_cFill).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("MinLength", m_nMinLength)
                            .append ("Fill", m_cFill)
                            .getToString ();
  }
}
