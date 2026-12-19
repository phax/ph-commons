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

import java.nio.CharBuffer;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;

/**
 * @author Apache Abdera
 */
@NotThreadSafe
public class CodepointIteratorCharBuffer extends AbstractCodepointIterator
{
  private final char [] m_aBuffer;

  /**
   * Constructor.
   *
   * @param aBuffer
   *        The char buffer to iterate. May not be <code>null</code>.
   */
  public CodepointIteratorCharBuffer (@NonNull final CharBuffer aBuffer)
  {
    super (aBuffer.position (), aBuffer.limit ());
    m_aBuffer = aBuffer.array ();
  }

  @Override
  protected char get ()
  {
    return m_nPosition < limit () ? m_aBuffer[m_nPosition++] : (char) -1;
  }

  @Override
  protected char get (final int index)
  {
    if (index < 0 || index >= m_nLimit)
      throw new ArrayIndexOutOfBoundsException (index);
    return m_aBuffer[index];
  }
}
