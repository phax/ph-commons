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
package com.helger.collection.iterator;

import java.util.NoSuchElementException;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.array.bytes.ByteArrayWrapper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;

/**
 * This is a small helper class for iterating over arrays of byte.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class ArrayIteratorByte
{
  public static final boolean DEFAULT_COPY_NEEDED = true;

  private final ByteArrayWrapper m_aBytes;
  private int m_nIndex = 0;

  /**
   * Constructor iterating over the whole array, copying the data.
   *
   * @param aArray
   *        The array to iterate. May not be <code>null</code>.
   */
  public ArrayIteratorByte (final byte @NonNull... aArray)
  {
    this (aArray, 0, aArray.length, DEFAULT_COPY_NEEDED);
  }

  /**
   * Constructor iterating over the whole array.
   *
   * @param aArray
   *        The array to iterate. May not be <code>null</code>.
   * @param bCopyNeeded
   *        <code>true</code> if the array should be copied, <code>false</code> to use it directly.
   */
  public ArrayIteratorByte (final byte @NonNull [] aArray, final boolean bCopyNeeded)
  {
    this (aArray, 0, aArray.length, bCopyNeeded);
  }

  /**
   * Constructor with offset and length
   *
   * @param aBytes
   *        Source array
   * @param nOfs
   *        Offset. Must be &ge; 0.
   * @param nLength
   *        Length. Must be &ge; 0.
   */
  public ArrayIteratorByte (final byte @NonNull [] aBytes, @Nonnegative final int nOfs, @Nonnegative final int nLength)
  {
    this (aBytes, nOfs, nLength, DEFAULT_COPY_NEEDED);
  }

  /**
   * Constructor with offset, length and copy flag.
   *
   * @param aBytes
   *        Source array. May not be <code>null</code>.
   * @param nOfs
   *        Offset. Must be &ge; 0.
   * @param nLength
   *        Length. Must be &ge; 0.
   * @param bCopyNeeded
   *        <code>true</code> if the array should be copied, <code>false</code> to use it directly.
   */
  public ArrayIteratorByte (final byte @NonNull [] aBytes,
                            @Nonnegative final int nOfs,
                            @Nonnegative final int nLength,
                            final boolean bCopyNeeded)
  {
    ValueEnforcer.isArrayOfsLen (aBytes, nOfs, nLength);
    m_aBytes = new ByteArrayWrapper (aBytes, nOfs, nLength, bCopyNeeded);
  }

  /**
   * @return <code>true</code> if there are more elements to iterate.
   */
  public boolean hasNext ()
  {
    return m_nIndex < m_aBytes.size ();
  }

  /**
   * @return The next byte value in the iteration.
   * @throws NoSuchElementException
   *         if there are no more elements.
   */
  public byte next ()
  {
    if (!hasNext ())
      throw new NoSuchElementException ();
    // Note: the offset is only non-0 if the source array was not copied
    return m_aBytes.bytes ()[m_aBytes.getOffset () + m_nIndex++];
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final ArrayIteratorByte rhs = (ArrayIteratorByte) o;
    return m_aBytes.equals (rhs.m_aBytes) && m_nIndex == rhs.m_nIndex;
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_aBytes).append (m_nIndex).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Bytes", m_aBytes).append ("Index", m_nIndex).getToString ();
  }
}
