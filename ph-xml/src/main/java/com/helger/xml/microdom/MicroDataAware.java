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
package com.helger.xml.microdom;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.clone.ICloneable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.string.StringHelper;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Default implementation of the {@link IMicroDataAware} interface.
 *
 * @author Philip Helger
 */
@NotThreadSafe
final class MicroDataAware implements IMicroDataAware, ICloneable <MicroDataAware>
{
  private final StringBuilder m_aSB;

  /**
   * Constructor with a character array subset.
   *
   * @param aChars
   *        The source character array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the array. Must be &ge; 0.
   * @param nLen
   *        The number of characters to use. Must be &ge; 0.
   */
  public MicroDataAware (final char @NonNull [] aChars, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    ValueEnforcer.isArrayOfsLen (aChars, nOfs, nLen);
    m_aSB = new StringBuilder (nLen + 16).append (aChars, nOfs, nLen);
  }

  /**
   * Constructor with a character sequence.
   *
   * @param aText
   *        The text to use. May be <code>null</code> or empty.
   */
  public MicroDataAware (@Nullable final CharSequence aText)
  {
    if (StringHelper.isEmpty (aText))
      m_aSB = new StringBuilder ();
    else
      m_aSB = new StringBuilder (aText);
  }

  /**
   * @return The mutable {@link StringBuilder} containing the data. Never <code>null</code>.
   */
  @NonNull
  public StringBuilder getData ()
  {
    return m_aSB;
  }

  /**
   * Set the data to the passed character sequence, replacing any existing data.
   *
   * @param aData
   *        The data to set. May be <code>null</code>.
   */
  public void setData (@Nullable final CharSequence aData)
  {
    m_aSB.setLength (0);
    m_aSB.append (aData);
  }

  /**
   * Append data to the end of the existing data.
   *
   * @param sData
   *        The data to append. May be <code>null</code>.
   */
  public void appendData (@Nullable final CharSequence sData)
  {
    m_aSB.append (sData);
  }

  /**
   * Append data from a character array subset to the end of the existing data.
   *
   * @param aChars
   *        The source character array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the array. Must be &ge; 0.
   * @param nLen
   *        The number of characters to append. Must be &ge; 0.
   */
  public void appendData (final char @NonNull [] aChars, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    ValueEnforcer.isArrayOfsLen (aChars, nOfs, nLen);
    m_aSB.append (aChars, nOfs, nLen);
  }

  /**
   * Append a single character to the end of the existing data.
   *
   * @param cChar
   *        The character to append.
   */
  public void appendData (final char cChar)
  {
    m_aSB.append (cChar);
  }

  /**
   * Prepend data to the beginning of the existing data.
   *
   * @param sData
   *        The data to prepend. May be <code>null</code>.
   */
  public void prependData (@Nullable final CharSequence sData)
  {
    m_aSB.insert (0, sData);
  }

  /**
   * Prepend data from a character array subset to the beginning of the existing data.
   *
   * @param aChars
   *        The source character array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the array. Must be &ge; 0.
   * @param nLen
   *        The number of characters to prepend. Must be &ge; 0.
   */
  public void prependData (final char @NonNull [] aChars, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    ValueEnforcer.isArrayOfsLen (aChars, nOfs, nLen);
    m_aSB.insert (0, aChars, nOfs, nLen);
  }

  /**
   * Prepend a single character to the beginning of the existing data.
   *
   * @param cChar
   *        The character to prepend.
   */
  public void prependData (final char cChar)
  {
    m_aSB.insert (0, cChar);
  }

  /**
   * @return A deep clone of this object. Never <code>null</code>.
   */
  @NonNull
  public MicroDataAware getClone ()
  {
    return new MicroDataAware (m_aSB);
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final MicroDataAware rhs = (MicroDataAware) o;
    return m_aSB.toString ().equals (rhs.m_aSB.toString ());
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_aSB.toString ()).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Data", m_aSB).getToString ();
  }
}
