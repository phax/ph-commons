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
package com.helger.base.io.streamprovider;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.array.bytes.ByteArrayWrapper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IHasByteArray;
import com.helger.base.tostring.ToStringGenerator;

/**
 * An {@link java.io.InputStream} provider based on a byte array.
 *
 * @author Philip Helger
 */
@NotThreadSafe ("Hands out the internal byte array")
public class ByteArrayInputStreamProvider implements IHasByteArray
{
  public static final boolean DEFAULT_COPY_NEEDED = false;

  private final ByteArrayWrapper m_aBytes;

  /**
   * Constructor using the entire byte array without copying.
   *
   * @param aData
   *        The byte data. May not be <code>null</code>.
   */
  public ByteArrayInputStreamProvider (final byte @NonNull [] aData)
  {
    this (aData, 0, aData.length, DEFAULT_COPY_NEEDED);
  }

  /**
   * Constructor using the entire byte array.
   *
   * @param aData
   *        The byte data. May not be <code>null</code>.
   * @param bCopyNeeded
   *        <code>true</code> if the data should be copied, <code>false</code> otherwise.
   */
  public ByteArrayInputStreamProvider (final byte @NonNull [] aData, final boolean bCopyNeeded)
  {
    this (aData, 0, aData.length, bCopyNeeded);
  }

  /**
   * Constructor using a portion of the byte array without copying.
   *
   * @param aData
   *        The byte data. May not be <code>null</code>.
   * @param nOfs
   *        Offset into the byte array. Must be &ge; 0.
   * @param nLen
   *        Length of bytes to use. Must be &ge; 0.
   */
  public ByteArrayInputStreamProvider (final byte @NonNull [] aData,
                                       @Nonnegative final int nOfs,
                                       @Nonnegative final int nLen)
  {
    this (aData, nOfs, nLen, DEFAULT_COPY_NEEDED);
  }

  /**
   * Constructor using a portion of the byte array.
   *
   * @param aData
   *        The byte data. May not be <code>null</code>.
   * @param nOfs
   *        Offset into the byte array. Must be &ge; 0.
   * @param nLen
   *        Length of bytes to use. Must be &ge; 0.
   * @param bCopyNeeded
   *        <code>true</code> if the data should be copied, <code>false</code> otherwise.
   */
  public ByteArrayInputStreamProvider (final byte @NonNull [] aData,
                                       @Nonnegative final int nOfs,
                                       @Nonnegative final int nLen,
                                       final boolean bCopyNeeded)
  {
    ValueEnforcer.isArrayOfsLen (aData, nOfs, nLen);
    m_aBytes = new ByteArrayWrapper (aData, nOfs, nLen, bCopyNeeded);
  }

  /** {@inheritDoc} */
  public final boolean isCopy ()
  {
    return m_aBytes.isCopy ();
  }

  /** {@inheritDoc} */
  @ReturnsMutableObject
  public final byte @NonNull [] bytes ()
  {
    return m_aBytes.bytes ();
  }

  /** {@inheritDoc} */
  @Nonnegative
  public final int getOffset ()
  {
    return m_aBytes.getOffset ();
  }

  /** {@inheritDoc} */
  @Nonnegative
  public final int size ()
  {
    return m_aBytes.size ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Bytes", m_aBytes).getToString ();
  }
}
