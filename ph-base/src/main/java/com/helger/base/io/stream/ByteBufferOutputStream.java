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
package com.helger.base.io.stream;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.array.ArrayHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IWriteToStream;
import com.helger.base.io.nonblocking.NonBlockingByteArrayInputStream;

/**
 * Wrapper for an {@link java.io.OutputStream} around a {@link java.nio.ByteBuffer}.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class ByteBufferOutputStream extends OutputStream implements IWriteToStream
{
  public static final int DEFAULT_BUF_SIZE = 1024;
  public static final boolean DEFAULT_CAN_GROW = true;

  private ByteBuffer m_aBuffer;
  private final boolean m_bCanGrow;

  /**
   * Create a new object with the {@link #DEFAULT_BUF_SIZE} buffer size and it can grow.
   */
  public ByteBufferOutputStream ()
  {
    this (DEFAULT_BUF_SIZE, DEFAULT_CAN_GROW);
  }

  /**
   * Constructor for an output stream than can grow.
   *
   * @param nBytes
   *        The initial number of bytes the buffer has. Must be &ge; 0.
   */
  public ByteBufferOutputStream (@Nonnegative final int nBytes)
  {
    this (nBytes, DEFAULT_CAN_GROW);
  }

  /**
   * Constructor
   *
   * @param nBytes
   *        The number of bytes the buffer has initially. Must be &ge; 0.
   * @param bCanGrow
   *        <code>true</code> if the buffer can grow, <code>false</code> otherwise.
   */
  public ByteBufferOutputStream (@Nonnegative final int nBytes, final boolean bCanGrow)
  {
    this (ByteBuffer.allocate (nBytes), bCanGrow);
  }

  /**
   * Constructor with an existing byte array to wrap. This output stream cannot grow!
   *
   * @param aArray
   *        The array to be backed by a {@link ByteBuffer}.
   */
  public ByteBufferOutputStream (final byte @NonNull [] aArray)
  {
    this (ByteBuffer.wrap (aArray), false);
  }

  /**
   * Constructor with an existing byte array to wrap. This output stream cannot grow!
   *
   * @param aArray
   *        The array to be backed by a {@link ByteBuffer}.
   * @param nOfs
   *        Offset into the byte array. Must be &ge; 0.
   * @param nLen
   *        Number of bytes to wrap. Must be &ge; 0.
   */
  public ByteBufferOutputStream (final byte @NonNull [] aArray,
                                 @Nonnegative final int nOfs,
                                 @Nonnegative final int nLen)
  {
    // Slice, so that the buffer starts at the offset - wrap alone would only set the position
    this (ByteBuffer.wrap (aArray, nOfs, nLen).slice (), false);
  }

  /**
   * Constructor
   *
   * @param aBuffer
   *        The byte buffer to use. May not be <code>null</code>.
   * @param bCanGrow
   *        <code>true</code> if the buffer can grow, <code>false</code> otherwise.
   */
  public ByteBufferOutputStream (@NonNull final ByteBuffer aBuffer, final boolean bCanGrow)
  {
    ValueEnforcer.notNull (aBuffer, "Buffer");

    m_aBuffer = aBuffer;
    m_bCanGrow = bCanGrow;
  }

  /**
   * @return The contained buffer. Never <code>null</code>.
   */
  @NonNull
  public ByteBuffer getBuffer ()
  {
    return m_aBuffer;
  }

  /**
   * @return <code>true</code> if this buffer can grow, <code>false</code> if not.
   */
  public boolean canGrow ()
  {
    return m_bCanGrow;
  }

  @Override
  public void close ()
  {}

  /**
   * Reset the backing byte buffer
   */
  public void reset ()
  {
    m_aBuffer.clear ();
  }

  /**
   * @return The number of bytes currently in the buffer. Always &ge; 0.
   */
  @Nonnegative
  public int size ()
  {
    return m_aBuffer.position ();
  }

  /**
   * Get everything as a big byte array, without altering the ByteBuffer. This works only if the
   * contained ByteBuffer has a backing array.
   *
   * @return The content of the buffer as a byte array. Never <code>null</code>.
   */
  @ReturnsMutableCopy
  public byte @NonNull [] getAsByteArray ()
  {
    final byte [] aArray = m_aBuffer.array ();
    final int nOfs = m_aBuffer.arrayOffset ();
    final int nLength = m_aBuffer.position ();

    return ArrayHelper.getCopy (aArray, nOfs, nLength);
  }

  /**
   * Get the current content as a {@link NonBlockingByteArrayInputStream}. This works only if the
   * contained ByteBuffer has a backing array.
   *
   * @param bCopyNeeded
   *        <code>true</code> if a copy of the underlying byte array is needed, <code>false</code>
   *        if the original array can be reused.
   * @return A new {@link NonBlockingByteArrayInputStream}. Never <code>null</code>.
   */
  @NonNull
  public NonBlockingByteArrayInputStream getAsByteArrayInputStream (final boolean bCopyNeeded)
  {
    final byte [] aBytes = m_aBuffer.array ();
    final int nOfs = m_aBuffer.arrayOffset ();
    final int nLength = m_aBuffer.position ();

    return new NonBlockingByteArrayInputStream (aBytes, nOfs, nLength, bCopyNeeded);
  }

  /**
   * Write everything currently contained to the specified buffer. If the passed buffer is too
   * small, a {@link java.nio.BufferOverflowException} is thrown. The copied elements are removed
   * from this streams buffer.
   *
   * @param aDestBuffer
   *        The destination buffer to write to. May not be <code>null</code>.
   */
  public void writeTo (@NonNull final ByteBuffer aDestBuffer)
  {
    writeTo (aDestBuffer, true);
  }

  /**
   * Write everything currently contained to the specified buffer. If the passed buffer is too
   * small, a {@link java.nio.BufferOverflowException} is thrown. The copied elements are removed
   * from this streams buffer.
   *
   * @param aDestBuffer
   *        The destination buffer to write to. May not be <code>null</code>.
   * @param bCompactBuffer
   *        <code>true</code> to compact the buffer afterwards, <code>false</code> otherwise.
   */
  public void writeTo (@NonNull final ByteBuffer aDestBuffer, final boolean bCompactBuffer)
  {
    ValueEnforcer.notNull (aDestBuffer, "DestBuffer");

    m_aBuffer.flip ();
    aDestBuffer.put (m_aBuffer);
    if (bCompactBuffer)
      m_aBuffer.compact ();
  }

  /**
   * Writes the current content to the passed buffer. The copied elements are removed from this
   * streams buffer.
   *
   * @param aBuf
   *        The buffer to be filled. May not be <code>null</code>.
   */
  public void writeTo (final byte @NonNull [] aBuf)
  {
    ValueEnforcer.notNull (aBuf, "Buffer");

    writeTo (aBuf, 0, aBuf.length, true);
  }

  /**
   * Writes the current content to the passed buffer. The copied elements are removed from this
   * streams buffer.
   *
   * @param aBuf
   *        The buffer to be filled. May not be <code>null</code>.
   * @param bCompactBuffer
   *        <code>true</code> to compact the buffer afterwards, <code>false</code> otherwise.
   */
  public void writeTo (final byte @NonNull [] aBuf, final boolean bCompactBuffer)
  {
    ValueEnforcer.notNull (aBuf, "Buffer");

    writeTo (aBuf, 0, aBuf.length, bCompactBuffer);
  }

  /**
   * Write current content to the passed byte array. The copied elements are removed from this
   * streams buffer.
   *
   * @param aBuf
   *        Byte array to write to. May not be <code>null</code>.
   * @param nOfs
   *        Offset to start writing. Must be &ge; 0.
   * @param nLen
   *        Number of bytes to copy. Must be &ge; 0.
   */
  public void writeTo (final byte @NonNull [] aBuf, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    writeTo (aBuf, nOfs, nLen, true);
  }

  /**
   * Write current content to the passed byte array. The copied elements are removed from this
   * streams buffer.
   *
   * @param aBuf
   *        Byte array to write to. May not be <code>null</code>.
   * @param nOfs
   *        Offset to start writing. Must be &ge; 0.
   * @param nLen
   *        Number of bytes to copy. Must be &ge; 0.
   * @param bCompactBuffer
   *        <code>true</code> to compact the buffer afterwards, <code>false</code> otherwise.
   */
  public void writeTo (final byte @NonNull [] aBuf,
                       @Nonnegative final int nOfs,
                       @Nonnegative final int nLen,
                       final boolean bCompactBuffer)
  {
    ValueEnforcer.isArrayOfsLen (aBuf, nOfs, nLen);

    m_aBuffer.flip ();
    m_aBuffer.get (aBuf, nOfs, nLen);
    if (bCompactBuffer)
      m_aBuffer.compact ();
  }

  /**
   * Write everything to the passed output stream and clear the contained buffer. This works only if
   * the contained ByteBuffer has a backing array.
   *
   * @param aOS
   *        The output stream to write to. May not be <code>null</code>.
   * @throws IOException
   *         In case of IO error
   */
  public void writeTo (@NonNull @WillNotClose final OutputStream aOS) throws IOException
  {
    writeTo (aOS, true);
  }

  /**
   * Write everything to the passed output stream and optionally clear the contained buffer. This
   * works only if the contained ByteBuffer has a backing array.
   *
   * @param aOS
   *        The output stream to write to. May not be <code>null</code>.
   * @param bClearBuffer
   *        <code>true</code> to clear the buffer, <code>false</code> to not do it. If
   *        <code>false</code> you may call {@link #reset()} to clear it manually afterwards.
   * @throws IOException
   *         In case of IO error
   */
  public void writeTo (@NonNull @WillNotClose final OutputStream aOS, final boolean bClearBuffer) throws IOException
  {
    ValueEnforcer.notNull (aOS, "OutputStream");

    aOS.write (m_aBuffer.array (), m_aBuffer.arrayOffset (), m_aBuffer.position ());
    if (bClearBuffer)
      m_aBuffer.clear ();
  }

  /**
   * Get the content as a string without modifying the buffer. This works only if the contained
   * ByteBuffer has a backing array.
   *
   * @param aCharset
   *        The charset to use. May not be <code>null</code>.
   * @return The String representation.
   */
  @NonNull
  public String getAsString (@NonNull final Charset aCharset)
  {
    return new String (m_aBuffer.array (), m_aBuffer.arrayOffset (), m_aBuffer.position (), aCharset);
  }

  private void _growBy (@Nonnegative final int nBytesToGrow)
  {
    final int nCurSize = m_aBuffer.capacity ();
    final int nNewSize = Math.max (nCurSize << 1, nCurSize + nBytesToGrow);
    final ByteBuffer aNewBuffer = ByteBuffer.allocate (nNewSize);
    m_aBuffer.flip ();
    aNewBuffer.put (m_aBuffer);
    m_aBuffer = aNewBuffer;
  }

  @Override
  public void write (final int b)
  {
    if (m_bCanGrow && !m_aBuffer.hasRemaining ())
      _growBy (1);

    m_aBuffer.put ((byte) b);
  }

  @Override
  public void write (final byte @NonNull [] aBuf, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    if (m_bCanGrow && nLen > m_aBuffer.remaining ())
      _growBy (nLen);

    m_aBuffer.put (aBuf, nOfs, nLen);
  }

  /**
   * Write the content from the passed byte buffer to this output stream.
   *
   * @param aSrcBuffer
   *        The buffer to use. May not be <code>null</code>.
   */
  public void write (@NonNull final ByteBuffer aSrcBuffer)
  {
    ValueEnforcer.notNull (aSrcBuffer, "SourceBuffer");

    if (m_bCanGrow && aSrcBuffer.remaining () > m_aBuffer.remaining ())
      _growBy (aSrcBuffer.remaining ());

    m_aBuffer.put (aSrcBuffer);
  }
}
