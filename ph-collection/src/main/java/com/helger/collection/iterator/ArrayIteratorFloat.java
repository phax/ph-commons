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

import java.util.Arrays;
import java.util.NoSuchElementException;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.array.ArrayHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;

/**
 * This is a small helper class for iterating over arrays of float.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class ArrayIteratorFloat
{
  private final float [] m_aArray;
  private int m_nIndex = 0;

  /**
   * Constructor iterating over the whole array.
   *
   * @param aArray
   *        The array to iterate. May not be <code>null</code>.
   */
  public ArrayIteratorFloat (final float @NonNull... aArray)
  {
    this (aArray, 0, aArray.length);
  }

  /**
   * constructor with offset and length
   *
   * @param aArray
   *        Source array
   * @param nOfs
   *        Offset. Must be &ge; 0.
   * @param nLength
   *        Length. Must be &ge; 0.
   */
  public ArrayIteratorFloat (final float @NonNull [] aArray,
                             @Nonnegative final int nOfs,
                             @Nonnegative final int nLength)
  {
    ValueEnforcer.isArrayOfsLen (aArray, nOfs, nLength);
    m_aArray = ArrayHelper.getCopy (aArray, nOfs, nLength);
  }

  /**
   * @return <code>true</code> if there are more elements to iterate.
   */
  public boolean hasNext ()
  {
    return m_nIndex < m_aArray.length;
  }

  /**
   * @return The next float value in the iteration.
   * @throws NoSuchElementException
   *         if there are no more elements.
   */
  public float next ()
  {
    if (!hasNext ())
      throw new NoSuchElementException ();
    return m_aArray[m_nIndex++];
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final ArrayIteratorFloat rhs = (ArrayIteratorFloat) o;
    return EqualsHelper.equals (m_aArray, rhs.m_aArray) && m_nIndex == rhs.m_nIndex;
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_aArray).append (m_nIndex).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Array", Arrays.toString (m_aArray))
                                       .append ("Index", m_nIndex)
                                       .getToString ();
  }

  /**
   * Create a new iterator for the given array with offset and length.
   *
   * @param aArray
   *        Source array. May not be <code>null</code>.
   * @param nOfs
   *        Offset. Must be &ge; 0.
   * @param nLength
   *        Length. Must be &ge; 0.
   * @return A new {@link ArrayIteratorFloat} instance. Never <code>null</code>.
   */
  @NonNull
  public static ArrayIteratorFloat createOfsLen (final float @NonNull [] aArray,
                                                 @Nonnegative final int nOfs,
                                                 @Nonnegative final int nLength)
  {
    return new ArrayIteratorFloat (aArray, nOfs, nLength);
  }

  /**
   * Create a new iterator for the given array from begin index (inclusive) to end index
   * (exclusive).
   *
   * @param aArray
   *        Source array. May not be <code>null</code>.
   * @param nBegin
   *        Begin index (inclusive). Must be &ge; 0.
   * @param nEnd
   *        End index (exclusive). Must be &ge; nBegin.
   * @return A new {@link ArrayIteratorFloat} instance. Never <code>null</code>.
   */
  @NonNull
  public static ArrayIteratorFloat createBeginEnd (final float @NonNull [] aArray,
                                                   @Nonnegative final int nBegin,
                                                   @Nonnegative final int nEnd)
  {
    if (nEnd < nBegin)
      throw new IllegalArgumentException ("Begin (" + nBegin + ") must be between 0 and < end (" + nEnd + ")");
    return createOfsLen (aArray, nBegin, nEnd - nBegin);
  }
}
