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
package com.helger.text.codepoint;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;

/**
 * @author Apache Abdera
 */
@NotThreadSafe
public class CodepointIteratorCharArray extends AbstractCodepointIterator
{
  private final char [] m_aBuffer;

  /**
   * Constructor iterating over the entire char array.
   *
   * @param aBuffer
   *        The char array to iterate. May not be <code>null</code>.
   */
  public CodepointIteratorCharArray (final char @NonNull [] aBuffer)
  {
    this (aBuffer, 0, aBuffer.length);
  }

  /**
   * Constructor iterating over a portion of the char array.
   *
   * @param aBuffer
   *        The char array to iterate. May not be <code>null</code>.
   * @param nOfs
   *        The start offset.
   * @param nLen
   *        The number of characters to iterate.
   */
  public CodepointIteratorCharArray (final char @NonNull [] aBuffer, final int nOfs, final int nLen)
  {
    super (nOfs, Math.min (aBuffer.length - nOfs, nLen));
    m_aBuffer = aBuffer;
  }

  @Override
  protected char get ()
  {
    if (m_nPosition < m_nLimit)
    {
      final char ret = m_aBuffer[m_nPosition];
      m_nPosition++;
      return ret;
    }
    return (char) -1;
  }

  @Override
  protected char get (final int nIndex)
  {
    if (nIndex < 0 || nIndex >= m_nLimit)
      throw new ArrayIndexOutOfBoundsException (nIndex);
    return m_aBuffer[nIndex];
  }
}
