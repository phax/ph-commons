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
import java.io.Reader;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.CheckForSigned;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;

/**
 * A non-synchronized copy of the class {@link java.io.StringReader}.<br>
 * Like the JDK class, a String source is read directly without copying it into a char array. A
 * char array source is read directly as well.<br>
 * Note: super class {@link Reader} uses the lock object internally only for
 * <code>long skip(long n)</code> and as this method is overwritten in here, the lock is never used.
 *
 * @author Philip Helger
 * @see java.io.StringReader
 */
@NotThreadSafe
public class NonBlockingStringReader extends Reader
{
  // Exactly one of the two sources is non-null while the reader is open
  private String m_sStr;
  private char [] m_aChars;
  private final int m_nOfs;
  private final int m_nLength;
  private int m_nNext;
  private int m_nMark;

  /**
   * Creates a new string reader from a char array.
   *
   * @param aChars
   *        The char array providing the character stream. May not be <code>null</code>.
   */
  public NonBlockingStringReader (final char @NonNull [] aChars)
  {
    this (aChars, 0, aChars.length);
  }

  /**
   * Creates a new string reader from a portion of a char array.
   *
   * @param aChars
   *        The char array providing the character stream. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the char array. Must be &ge; 0.
   * @param nLen
   *        The number of chars to read. Must be &ge; 0.
   */
  public NonBlockingStringReader (final char @NonNull [] aChars,
                                  @Nonnegative final int nOfs,
                                  @Nonnegative final int nLen)
  {
    ValueEnforcer.isArrayOfsLen (aChars, nOfs, nLen);
    m_sStr = null;
    m_aChars = aChars;
    m_nOfs = nOfs;
    m_nLength = nOfs + nLen;
    m_nNext = m_nMark = nOfs;
  }

  /**
   * Creates a new string reader.
   *
   * @param sStr
   *        String providing the character stream. May not be <code>null</code>.
   */
  public NonBlockingStringReader (@NonNull final String sStr)
  {
    this (sStr, 0, sStr.length ());
  }

  /**
   * Creates a new string reader from a portion of a String.
   *
   * @param sStr
   *        The String providing the character stream. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the string. Must be &ge; 0.
   * @param nLen
   *        The number of chars to read. Must be &ge; 0.
   */
  public NonBlockingStringReader (@NonNull final String sStr, @Nonnegative final int nOfs, @Nonnegative final int nLen)
  {
    ValueEnforcer.notNull (sStr, "String");
    ValueEnforcer.isGE0 (nOfs, "Offset");
    ValueEnforcer.isGE0 (nLen, "Length");
    ValueEnforcer.isTrue (nOfs <= sStr.length () - nLen,
                          () -> "Offset (" +
                                nOfs +
                                ") + length (" +
                                nLen +
                                ") exceeds string length (" +
                                sStr.length () +
                                ")");
    m_sStr = sStr;
    m_aChars = null;
    m_nOfs = nOfs;
    m_nLength = nOfs + nLen;
    m_nNext = m_nMark = nOfs;
  }

  /**
   * Check to make sure that the stream has not been closed
   *
   * @throws IOException
   *         When the string is closed
   */
  private void _ensureOpen () throws IOException
  {
    if (m_sStr == null && m_aChars == null)
      throw new IOException ("Stream closed");
  }

  /**
   * Reads a single character.
   *
   * @return The character read, or -1 if the end of the stream has been reached
   * @exception IOException
   *            If an I/O error occurs
   */
  @Override
  @CheckForSigned
  public int read () throws IOException
  {
    _ensureOpen ();
    if (m_nNext >= m_nLength)
      return -1;
    final String sStr = m_sStr;
    if (sStr != null)
      return sStr.charAt (m_nNext++);
    return m_aChars[m_nNext++];
  }

  /**
   * Reads characters into a portion of an array.
   *
   * @param aBuf
   *        Destination buffer
   * @param nOfs
   *        Offset at which to start writing characters
   * @param nLen
   *        Maximum number of characters to read
   * @return The number of characters read, or -1 if the end of the stream has been reached
   * @exception IOException
   *            If an I/O error occurs
   */
  @Override
  @CheckForSigned
  public int read (final char @NonNull [] aBuf,
                   @Nonnegative final int nOfs,
                   @Nonnegative final int nLen) throws IOException
  {
    _ensureOpen ();
    ValueEnforcer.isArrayOfsLen (aBuf, nOfs, nLen);

    if (nLen == 0)
      return 0;
    if (m_nNext >= m_nLength)
      return -1;
    final int nChars = Math.min (m_nLength - m_nNext, nLen);
    final String sStr = m_sStr;
    if (sStr != null)
      sStr.getChars (m_nNext, m_nNext + nChars, aBuf, nOfs);
    else
      System.arraycopy (m_aChars, m_nNext, aBuf, nOfs, nChars);
    m_nNext += nChars;
    return nChars;
  }

  /**
   * Skips the specified number of characters in the stream. Returns the number of characters that
   * were skipped.
   * <p>
   *
   * @param nCharsToSkip
   *        The parameter may be negative, even though the <code>skip</code> method of the
   *        {@link Reader} superclass throws an exception in this case. Negative values of the
   *        parameter cause the stream to skip backwards. Negative return values indicate a skip
   *        backwards. It is not possible to skip backwards past the beginning of the source,
   *        which is the offset passed in the constructor.
   * @return If the entire string has been read or skipped, then this method has no effect and
   *         always returns 0.
   * @exception IOException
   *            If an I/O error occurs
   */
  @Override
  public long skip (final long nCharsToSkip) throws IOException
  {
    _ensureOpen ();
    if (m_nNext >= m_nLength)
      return 0;
    // Bound skip by beginning and end of the source
    long n = Math.min ((long) m_nLength - m_nNext, nCharsToSkip);
    n = Math.max ((long) m_nOfs - m_nNext, n);
    m_nNext += (int) n;
    return n;
  }

  /**
   * Tells whether this stream is ready to be read.
   *
   * @return <code>true</code> if the next read() is guaranteed not to block for input
   * @exception IOException
   *            If the stream is closed
   */
  @Override
  public boolean ready () throws IOException
  {
    _ensureOpen ();
    return true;
  }

  /**
   * Tells whether this stream supports the mark() operation, which it does.
   *
   * @return always <code>true</code>
   */
  @Override
  public boolean markSupported ()
  {
    return true;
  }

  /**
   * Marks the present position in the stream. Subsequent calls to reset() will reposition the
   * stream to this point.
   *
   * @param nReadAheadLimit
   *        Limit on the number of characters that may be read while still preserving the mark.
   *        Because the stream's input comes from a string, there is no actual limit, so this
   *        argument must not be negative, but is otherwise ignored.
   * @exception IllegalArgumentException
   *            If readAheadLimit is &lt; 0
   * @exception IOException
   *            If an I/O error occurs
   */
  @Override
  public void mark (final int nReadAheadLimit) throws IOException
  {
    ValueEnforcer.isGE0 (nReadAheadLimit, "ReadAheadLimit");

    _ensureOpen ();
    m_nMark = m_nNext;
  }

  /**
   * Resets the stream to the most recent mark, or to the beginning of the string if it has never
   * been marked.
   *
   * @exception IOException
   *            If an I/O error occurs
   */
  @Override
  public void reset () throws IOException
  {
    _ensureOpen ();
    m_nNext = m_nMark;
  }

  /**
   * Closes the stream and releases any system resources associated with it. Once the stream has
   * been closed, further read(), ready(), mark(), or reset() invocations will throw an IOException.
   * Closing a previously closed stream has no effect.
   */
  @Override
  public void close ()
  {
    m_sStr = null;
    m_aChars = null;
  }
}
