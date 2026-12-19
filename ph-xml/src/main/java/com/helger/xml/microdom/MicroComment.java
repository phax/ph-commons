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

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Default implementation of the {@link IMicroComment} interface.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class MicroComment extends AbstractMicroNode implements IMicroComment
{
  private final MicroDataAware m_aData;

  /**
   * Constructor with a character array.
   *
   * @param aChars
   *        The character array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the array. Must be &ge; 0.
   * @param nLen
   *        The number of characters. Must be &ge; 0.
   */
  public MicroComment (final char @NonNull [] aChars, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    m_aData = new MicroDataAware (aChars, nOfs, nLen);
  }

  /**
   * Constructor with text.
   *
   * @param sText
   *        The comment text. May be <code>null</code>.
   */
  public MicroComment (@Nullable final CharSequence sText)
  {
    m_aData = new MicroDataAware (sText);
  }

  private MicroComment (@NonNull final MicroDataAware aData)
  {
    m_aData = aData.getClone ();
  }

  /** {@inheritDoc} */
  @NonNull
  public EMicroNodeType getType ()
  {
    return EMicroNodeType.COMMENT;
  }

  /** {@inheritDoc} */
  @NonNull
  @Nonempty
  public String getNodeName ()
  {
    return "#comment";
  }

  @Override
  @NonNull
  public String getNodeValue ()
  {
    return getData ().toString ();
  }

  /** {@inheritDoc} */
  @NonNull
  public CharSequence getData ()
  {
    return m_aData.getData ();
  }

  /** {@inheritDoc} */
  public void appendData (@Nullable final CharSequence sData)
  {
    m_aData.appendData (sData);
  }

  /** {@inheritDoc} */
  public void appendData (final char @NonNull [] aChars, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    m_aData.appendData (aChars, nOfs, nLen);
  }

  /** {@inheritDoc} */
  public void appendData (final char cChar)
  {
    m_aData.appendData (cChar);
  }

  /** {@inheritDoc} */
  public void prependData (@Nullable final CharSequence sData)
  {
    m_aData.prependData (sData);
  }

  /** {@inheritDoc} */
  public void prependData (final char @NonNull [] aChars, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    m_aData.prependData (aChars, nOfs, nLen);
  }

  /** {@inheritDoc} */
  public void prependData (final char cChar)
  {
    m_aData.prependData (cChar);
  }

  /** {@inheritDoc} */
  public void setData (@Nullable final CharSequence sData)
  {
    m_aData.setData (sData);
  }

  /** {@inheritDoc} */
  @NonNull
  public IMicroComment getClone ()
  {
    return new MicroComment (m_aData);
  }

  /** {@inheritDoc} */
  public boolean isEqualContent (@Nullable final IMicroNode o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final MicroComment rhs = (MicroComment) o;
    return m_aData.equals (rhs.m_aData);
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ()).append ("Text", getData ()).getToString ();
  }
}
