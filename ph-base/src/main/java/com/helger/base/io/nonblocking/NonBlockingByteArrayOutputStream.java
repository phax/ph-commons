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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Arrays;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.array.ArrayHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.iface.IHasSize;
import com.helger.base.io.iface.IWriteToStream;
import com.helger.base.tostring.ToStringGenerator;

/**
 * A non-synchronized copy of the class {@link java.io.ByteArrayOutputStream}.
 *
 * @author Philip Helger
 * @see java.io.ByteArrayOutputStream
 */
@NotThreadSafe
public class NonBlockingByteArrayOutputStream extends OutputStream implements IHasSize, IWriteToStream
{
  /**
   * The maximum array length that is used when growing the buffer, as some VMs reserve header words
   * in an array. Same value as in the JDK internal class <code>jdk.internal.util.ArraysSupport</code>.
   */
  private static final int SOFT_MAX_ARRAY_LENGTH = Integer.MAX_VALUE - 8;

  /**
   * The buffer where data is stored.
   */
  protected byte [] m_aBuf;

  /**
   * The number of valid bytes in the buffer.
   */
  protected int m_nCount;

  /**
   * Creates a new byte array output stream. The buffer capacity is initially 32 bytes, though its
   * size increases if necessary.
   */
  public NonBlockingByteArrayOutputStream ()
  {
    this (32);
  }

  /**
   * Creates a new byte array output stream, with a buffer capacity of the specified size, in bytes.
   *
   * @param nSize
   *        the initial size.
   * @exception IllegalArgumentException
   *            if size is negative.
   */
  public NonBlockingByteArrayOutputStream (@Nonnegative final int nSize)
  {
    ValueEnforcer.isGE0 (nSize, "Size");
    m_aBuf = new byte [nSize];
  }

  /**
   * Computes a new array length, overflow-conscious, like
   * <code>jdk.internal.util.ArraysSupport.newLength</code>.
   *
   * @param nOldLength
   *        The current array length. Must be &ge; 0.
   * @param nMinGrowth
   *        The minimum required growth. Must be &gt; 0.
   * @param nPrefGrowth
   *        The preferred growth. Must be &ge; 0.
   * @return The new array length
   * @throws OutOfMemoryError
   *         If the required length exceeds {@link Integer#MAX_VALUE}
   */
  private static int _newLength (final int nOldLength, final int nMinGrowth, final int nPrefGrowth)
  {
    // May overflow
    final int nPrefLength = nOldLength + Math.max (nMinGrowth, nPrefGrowth);
    if (0 < nPrefLength && nPrefLength <= SOFT_MAX_ARRAY_LENGTH)
      return nPrefLength;

    // Rare case - a separate method "hugeLength" in the JDK
    final int nMinLength = nOldLength + nMinGrowth;
    if (nMinLength < 0)
      throw new OutOfMemoryError ("Required array length " + nOldLength + " + " + nMinGrowth + " is too large");
    if (nMinLength <= SOFT_MAX_ARRAY_LENGTH)
      return SOFT_MAX_ARRAY_LENGTH;
    return nMinLength;
  }

  /**
   * Increases the capacity if necessary to ensure that it can hold at least the number of elements
   * specified by the minimum capacity argument.
   *
   * @param nMinCapacity
   *        the desired minimum capacity. A negative value (from an overflow) is ignored, so that the
   *        following array copy fails.
   */
  private void _ensureCapacity (final int nMinCapacity)
  {
    final int nOldCapacity = m_aBuf.length;
    final int nMinGrowth = nMinCapacity - nOldCapacity;
    if (nMinGrowth > 0)
      m_aBuf = Arrays.copyOf (m_aBuf, _newLength (nOldCapacity, nMinGrowth, nOldCapacity));
  }

  /**
   * Writes the specified byte to this byte array output stream.
   *
   * @param b
   *        the byte to be written.
   */
  @Override
  public void write (final int b)
  {
    _ensureCapacity (m_nCount + 1);
    m_aBuf[m_nCount] = (byte) b;
    m_nCount++;
  }

  /*
   * Just overloaded to avoid the IOException in the generic OutputStream.write method.
   */
  @Override
  public void write (final byte @NonNull [] aBuf)
  {
    write (aBuf, 0, aBuf.length);
  }

  /**
   * Writes <code>nLen</code> bytes from the specified byte array starting at offset
   * <code>nOfs</code> to this byte array output stream.
   *
   * @param aBuf
   *        the data.
   * @param nOfs
   *        the start offset in the data.
   * @param nLen
   *        the number of bytes to write.
   */
  @Override
  public void write (final byte @NonNull [] aBuf, final int nOfs, final int nLen)
  {
    // Disable because this can have a performance impact!
    if (false)
      ValueEnforcer.isArrayOfsLen (aBuf, nOfs, nLen);
    if (nLen > 0)
    {
      _ensureCapacity (m_nCount + nLen);
      System.arraycopy (aBuf, nOfs, m_aBuf, m_nCount, nLen);
      m_nCount += nLen;
    }
  }

  /**
   * Writes the complete contents of the specified byte array to this output stream. This method is
   * equivalent to {@link #write(byte[]) write(aBuf)} and exists for compatibility with
   * {@link java.io.ByteArrayOutputStream#writeBytes(byte[])}.
   *
   * @param aBuf
   *        the data. May not be <code>null</code>.
   * @since 12.9.1
   */
  public void writeBytes (final byte @NonNull [] aBuf)
  {
    write (aBuf, 0, aBuf.length);
  }

  /**
   * Writes the complete contents of this byte array output stream to the specified output stream
   * argument, as if by calling the output stream's write method using
   * <code>out.write(buf, 0, count)</code>. The content of this stream is not altered by calling
   * this method.
   *
   * @param aOS
   *        the output stream to which to write the data. May not be <code>null</code>.
   * @exception IOException
   *            if an I/O error occurs.
   */
  public void writeTo (@NonNull @WillNotClose final OutputStream aOS) throws IOException
  {
    aOS.write (m_aBuf, 0, m_nCount);
  }

  /**
   * Reads the given {@link InputStream} completely into the buffer.
   *
   * @param aIS
   *        the InputStream to read from. May not be <code>null</code>. Is not closed internally.
   * @throws IOException
   *         If reading fails
   */
  public void readFrom (@NonNull @WillNotClose final InputStream aIS) throws IOException
  {
    while (true)
    {
      // reallocate if full
      _ensureCapacity (m_nCount + 1);

      final int nBytesRead = aIS.read (m_aBuf, m_nCount, m_aBuf.length - m_nCount);
      if (nBytesRead < 0)
        return;
      m_nCount += nBytesRead;
    }
  }

  /**
   * Resets the <code>count</code> field of this byte array output stream to zero, so that all
   * currently accumulated output in the output stream is discarded. The output stream can be used
   * again, reusing the already allocated buffer space.
   */
  public void reset ()
  {
    m_nCount = 0;
  }

  /**
   * Creates a newly allocated byte array. Its size is the current size of this output stream and
   * the valid contents of the buffer have been copied into it.<br>
   * If you are sure, that this OutputStream is not altered anymore, it maybe preferred to use
   * {@link #getBufferOrCopy()} because it avoids copying the internal buffer if the size matches
   * exactly.
   *
   * @return the current contents of this output stream, as a byte array.
   */
  @ReturnsMutableCopy
  public byte @NonNull [] toByteArray ()
  {
    return Arrays.copyOf (m_aBuf, m_nCount);
  }

  /**
   * Get the byte at the specified index
   *
   * @param nIndex
   *        The index to use. Must be &ge; 0 and &lt; count
   * @return The byte at the specified position
   */
  public byte getByteAt (@Nonnegative final int nIndex)
  {
    ValueEnforcer.isBetweenInclusive (nIndex, "Index", 0, m_nCount - 1);
    return m_aBuf[nIndex];
  }

  /**
   * @return The number of pre-allocated bytes. Always &ge; 0.
   */
  @Nonnegative
  public int getBufferSize ()
  {
    return m_aBuf.length;
  }

  /**
   * Returns the current size of the buffer.
   *
   * @return the value of the <code>count</code> field, which is the number of valid bytes in this
   *         output stream.
   */
  @Nonnegative
  public int size ()
  {
    return m_nCount;
  }

  /** {@inheritDoc} */
  public boolean isEmpty ()
  {
    return m_nCount == 0;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isNotEmpty ()
  {
    return m_nCount > 0;
  }

  /**
   * Check if the buffer starts with the specified byte array.
   *
   * @param aBytes
   *        The bytes to check against. May not be <code>null</code>.
   * @return <code>true</code> if the buffer starts with the specified bytes.
   */
  public boolean startsWith (final byte @NonNull [] aBytes)
  {
    return ArrayHelper.startsWith (m_aBuf, m_nCount, aBytes);
  }

  /**
   * Check if the buffer starts with the specified byte array.
   *
   * @param aBytes
   *        The bytes to check against. May not be <code>null</code>.
   * @param nOfs
   *        Offset into the byte array. Must be &ge; 0.
   * @param nLen
   *        Length of bytes to check. Must be &ge; 0.
   * @return <code>true</code> if the buffer starts with the specified bytes.
   */
  public boolean startsWith (final byte @NonNull [] aBytes, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    return ArrayHelper.startsWith (m_aBuf, m_nCount, aBytes, nOfs, nLen);
  }

  /**
   * Converts the buffer's contents into a string by decoding the bytes using the specified
   * {@link java.nio.charset.Charset charsetName}. The length of the new <code>String</code> is a
   * function of the charset, and hence may not be equal to the length of the byte array.
   * <p>
   * This method always replaces malformed-input and unmappable-character sequences with this
   * charset's default replacement string. The {@link java.nio.charset.CharsetDecoder} class should
   * be used when more control over the decoding process is required.
   *
   * @param aCharset
   *        the charset to be used. May not be <code>null</code>.
   * @return String decoded from the buffer's contents.
   */
  @NonNull
  public String getAsString (@NonNull final Charset aCharset)
  {
    return new String (m_aBuf, 0, m_nCount, aCharset);
  }

  /**
   * Converts the buffer's contents into a string by decoding the bytes using the specified
   * {@link java.nio.charset.Charset charsetName}. The length of the new <code>String</code> is a
   * function of the charset, and hence may not be equal to the length of the byte array.
   * <p>
   * This method always replaces malformed-input and unmappable-character sequences with this
   * charset's default replacement string. The {@link java.nio.charset.CharsetDecoder} class should
   * be used when more control over the decoding process is required.
   *
   * @param nLength
   *        The number of bytes to be converted to a String. Must be &ge; 0.
   * @param aCharset
   *        the charset to be used. May not be <code>null</code>.
   * @return String decoded from the buffer's contents.
   */
  @NonNull
  public String getAsString (@Nonnegative final int nLength, @NonNull final Charset aCharset)
  {
    ValueEnforcer.isBetweenInclusive (nLength, "Length", 0, m_nCount);
    return new String (m_aBuf, 0, nLength, aCharset);
  }

  /**
   * Converts the buffer's contents into a string by decoding the bytes using the specified
   * {@link java.nio.charset.Charset charsetName}. The length of the new <code>String</code> is a
   * function of the charset, and hence may not be equal to the length of the byte array.
   * <p>
   * This method always replaces malformed-input and unmappable-character sequences with this
   * charset's default replacement string. The {@link java.nio.charset.CharsetDecoder} class should
   * be used when more control over the decoding process is required.
   *
   * @param nOfs
   *        The start index to use
   * @param nLength
   *        The number of bytes to be converted to a String. Must be &ge; 0.
   * @param aCharset
   *        the charset to be used. May not be <code>null</code>.
   * @return String decoded from the buffer's contents.
   */
  @NonNull
  public String getAsString (@Nonnegative final int nOfs,
                             @Nonnegative final int nLength,
                             @NonNull final Charset aCharset)
  {
    ValueEnforcer.isGE0 (nOfs, "Index");
    ValueEnforcer.isBetweenInclusive (nLength, "Length", 0, m_nCount - nOfs);
    return new String (m_aBuf, nOfs, nLength, aCharset);
  }

  /**
   * @return The internally used byte buffer. Never <code>null</code>. Handle with care!
   */
  @ReturnsMutableObject
  public byte @NonNull [] directGetBuffer ()
  {
    return m_aBuf;
  }

  /**
   * @return The direct buffer, if the array size and the count are identical, a copy otherwise.
   * @see #size()
   * @see #directGetBuffer()
   * @see #toByteArray()
   * @since 9.1.3
   */
  public byte @NonNull [] getBufferOrCopy ()
  {
    if (m_aBuf.length == m_nCount)
      return directGetBuffer ();
    // Copy is needed
    return toByteArray ();
  }

  /**
   * Closing a <code>ByteArrayOutputStream</code> has no effect. The methods in this class can be
   * called after the stream has been closed without generating an <code>IOException</code>. This
   * operation does nothing on this class.
   */
  @Override
  public void close ()
  {
    // Never clear a member here - the byte array may be used outside after this
    // stream was closed!
  }

  /**
   * Create a new InputStream from the contained byte array <b>WITHOUT COPYING</b> it. So please be
   * careful as this method is not thread-safe and any modifications done later on this object are
   * <b>NOT</b> reflected in the InputStream!<br>
   * This is a shortcut for
   * <code>new NonBlockingByteArrayInputStream (directGetBuffer (), 0, getSize ())</code>
   *
   * @return A new {@link NonBlockingByteArrayInputStream}.
   * @since 9.0.0
   */
  @NonNull
  public NonBlockingByteArrayInputStream getAsInputStream ()
  {
    return new NonBlockingByteArrayInputStream (m_aBuf, 0, m_nCount);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Buf#", m_aBuf.length).append ("Count", m_nCount).getToString ();
  }
}
