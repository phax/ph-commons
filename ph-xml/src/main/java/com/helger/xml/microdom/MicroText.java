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
 * Default implementation of the {@link IMicroText} interface.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class MicroText extends AbstractMicroNode implements IMicroText
{
  /** By default the text is not ignorable whitespaces */
  public static final boolean DEFAULT_IGNORABLE_WHITESPACE = false;
  /** By default the text should be XML escaped when emitting to a file etc. */
  public static final boolean DEFAULT_ESCAPE = true;

  private final MicroDataAware m_aData;
  private final boolean m_bIgnorableWhitespace;
  private boolean m_bEscape = DEFAULT_ESCAPE;

  /**
   * Constructor with a character array.
   *
   * @param aChars
   *        The character array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the array. Must be &ge; 0.
   * @param nLen
   *        The number of characters. Must be &ge; 0.
   * @param bIgnorableWhitespace
   *        <code>true</code> if this is ignorable whitespace.
   */
  public MicroText (final char @NonNull [] aChars,
                    @Nonnegative final int nOfs,
                    @Nonnegative final int nLen,
                    final boolean bIgnorableWhitespace)
  {
    m_aData = new MicroDataAware (aChars, nOfs, nLen);
    m_bIgnorableWhitespace = bIgnorableWhitespace;
  }

  /**
   * Constructor with text.
   *
   * @param sText
   *        The text content. May be <code>null</code>.
   */
  public MicroText (@Nullable final CharSequence sText)
  {
    this (sText, DEFAULT_IGNORABLE_WHITESPACE);
  }

  /**
   * Constructor with text and ignorable whitespace flag.
   *
   * @param sText
   *        The text content. May be <code>null</code>.
   * @param bIgnorableWhitespace
   *        <code>true</code> if this is ignorable whitespace.
   */
  public MicroText (@Nullable final CharSequence sText, final boolean bIgnorableWhitespace)
  {
    m_aData = new MicroDataAware (sText);
    m_bIgnorableWhitespace = bIgnorableWhitespace;
  }

  /**
   * Constructor for cloning
   *
   * @param aData
   *        Cloned data
   * @param bIgnorableWhitespace
   *        ignorable whitespace?
   * @param bEscape
   *        escape text as XML when writing?
   */
  private MicroText (@NonNull final MicroDataAware aData, final boolean bIgnorableWhitespace, final boolean bEscape)
  {
    m_aData = aData;
    m_bIgnorableWhitespace = bIgnorableWhitespace;
    m_bEscape = bEscape;
  }

  /** {@inheritDoc} */
  @NonNull
  public EMicroNodeType getType ()
  {
    return EMicroNodeType.TEXT;
  }

  /** {@inheritDoc} */
  @NonNull
  @Nonempty
  public String getNodeName ()
  {
    return "#text";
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
  public boolean isElementContentWhitespace ()
  {
    return m_bIgnorableWhitespace;
  }

  /** {@inheritDoc} */
  public boolean isEscape ()
  {
    return m_bEscape;
  }

  /** {@inheritDoc} */
  @NonNull
  public MicroText setEscape (final boolean bEscape)
  {
    m_bEscape = bEscape;
    return this;
  }

  /** {@inheritDoc} */
  @NonNull
  public IMicroText getClone ()
  {
    return new MicroText (m_aData.getClone (), m_bIgnorableWhitespace, m_bEscape);
  }

  /** {@inheritDoc} */
  public boolean isEqualContent (@Nullable final IMicroNode o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final MicroText rhs = (MicroText) o;
    return m_aData.equals (rhs.m_aData) && m_bIgnorableWhitespace == rhs.m_bIgnorableWhitespace;
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("Text", getData ())
                            .append ("IgnorableWhitspace", m_bIgnorableWhitespace)
                            .append ("Escape", m_bEscape)
                            .getToString ();
  }
}
