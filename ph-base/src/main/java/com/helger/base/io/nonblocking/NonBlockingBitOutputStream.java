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
package com.helger.base.io.nonblocking;

import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteOrder;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillCloseWhenClosed;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.CGlobal;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.stream.StreamHelper;
import com.helger.base.tostring.ToStringGenerator;

/**
 * The {@link NonBlockingBitOutputStream} allows writing individual bits to a general Java
 * OutputStream. Like the various Stream-classes from Java, the BitOutputStream has to be created
 * based on another OutputStream. This class is able to write a single bit to a stream (even though
 * a byte has to be filled until the data is flushed to the underlying output stream). It is also
 * able to write an integer value to the stream using the specified number of bits.<br>
 * For a thread-safe version see BitOutputStream.
 *
 * @author Andreas Jakl
 * @author Philip Helger
 */
@NotThreadSafe
public class NonBlockingBitOutputStream implements Closeable, Flushable
{
  private static final Logger LOGGER = LoggerFactory.getLogger (NonBlockingBitOutputStream.class);

  /**
   * The Java OutputStream that is used to write completed bytes.
   */
  private OutputStream m_aOS;

  private final boolean m_bHighOrderBitFirst;

  /**
   * The temporary buffer containing the individual bits until a byte has been completed and can be
   * committed to the output stream.
   */
  private int m_nBuffer;

  /**
   * Counts how many bits have been cached up to now.
   */
  private int m_nBufferedBitCount;

  /**
   * Create a new bit output stream based on an existing Java OutputStream.
   *
   * @param aOS
   *        the output stream this class should use. May not be <code>null</code>.
   * @param aByteOrder
   *        The non-<code>null</code> byte order to use.
   */
  public NonBlockingBitOutputStream (@NonNull @WillCloseWhenClosed final OutputStream aOS, @NonNull final ByteOrder aByteOrder)
  {
    ValueEnforcer.notNull (aOS, "OutputStream");
    ValueEnforcer.notNull (aByteOrder, "ByteOrder");

    m_aOS = aOS;
    m_bHighOrderBitFirst = aByteOrder.equals (ByteOrder.LITTLE_ENDIAN);
    m_nBufferedBitCount = 0;
  }

  /**
   * @return The byte order used. Never <code>null</code>.
   */
  @NonNull
  public ByteOrder getByteOrder ()
  {
    return m_bHighOrderBitFirst ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN;
  }

  /**
   * Write a single bit to the stream. It will only be flushed to the underlying OutputStream when a
   * byte has been completed or when flush() manually.
   *
   * @param nBit
   *        1 if the bit should be set, 0 if not
   * @throws IOException
   *         In case writing to the output stream failed
   */
  public void writeBit (final int nBit) throws IOException
  {
    if (m_aOS == null)
      throw new IllegalStateException ("BitOutputStream is already closed");
    if (nBit != CGlobal.BIT_NOT_SET && nBit != CGlobal.BIT_SET)
      throw new IllegalArgumentException (nBit + " is not a bit");

    if (nBit == CGlobal.BIT_SET)
      if (m_bHighOrderBitFirst)
        m_nBuffer |= (nBit << (7 - m_nBufferedBitCount));
      else
        m_nBuffer |= (nBit << m_nBufferedBitCount);

    ++m_nBufferedBitCount;
    if (m_nBufferedBitCount == CGlobal.BITS_PER_BYTE)
      flush ();
  }

  /**
   * Write the specified number of bits from the int value to the stream. Corresponding to the
   * InputStream, the bits are written starting at the highest bit ( &gt;&gt; aNumberOfBits ), going
   * down to the lowest bit ( &gt;&gt; 0 ).
   *
   * @param nValue
   *        the int containing the bits that should be written to the stream.
   * @param nNumBits
   *        how many bits of the integer should be written to the stream.
   * @throws IOException
   *         In case writing to the output stream failed
   */
  public void writeBits (final int nValue, @Nonnegative final int nNumBits) throws IOException
  {
    ValueEnforcer.isBetweenInclusive (nNumBits, "NumberOfBits", 1, CGlobal.BITS_PER_INT);

    for (int i = nNumBits - 1; i >= 0; i--)
      writeBit ((nValue >> i) & 1);
  }

  /**
   * Write the current cache to the stream and reset the buffer.
   *
   * @throws IOException
   *         In case writing to the output stream failed
   */
  public void flush () throws IOException
  {
    if (m_nBufferedBitCount > 0)
    {
      if (m_nBufferedBitCount != CGlobal.BITS_PER_BYTE)
        if (LOGGER.isDebugEnabled ())
          LOGGER.debug ("Flushing BitOutputStream with only " + m_nBufferedBitCount + " bits");
      m_aOS.write ((byte) m_nBuffer);
      m_nBufferedBitCount = 0;
      m_nBuffer = 0;
    }
  }

  /**
   * Flush the data and close the underlying output stream.
   */
  public void close ()
  {
    StreamHelper.flush (this);
    StreamHelper.close (m_aOS);
    m_aOS = null;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("OS", m_aOS)
                                       .append ("HighOrderBitFirst", m_bHighOrderBitFirst)
                                       .append ("Buffer", m_nBuffer)
                                       .append ("BitCount", m_nBufferedBitCount)
                                       .getToString ();
  }
}
