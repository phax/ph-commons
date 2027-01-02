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
package com.helger.base.charset;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.UnsupportedCharsetException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SortedMap;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillCloseWhenClosed;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.CodingStyleguideUnaware;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.array.ArrayHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IHasInputStream;
import com.helger.base.io.nonblocking.NonBlockingPushbackInputStream;
import com.helger.base.io.stream.StreamHelper;
import com.helger.base.string.StringHelper;

/**
 * Whole lotta charset management routines.
 *
 * @author Philip Helger
 */
@Immutable
public final class CharsetHelper
{
  private static final Logger LOGGER = LoggerFactory.getLogger (CharsetHelper.class);

  @CodingStyleguideUnaware
  private static final SortedMap <String, Charset> ALL_CHARSETS;

  static
  {
    // Returns an immutable object
    ALL_CHARSETS = Charset.availableCharsets ();
  }

  @PresentForCodeCoverage
  private static final CharsetHelper INSTANCE = new CharsetHelper ();

  private CharsetHelper ()
  {}

  /**
   * Resolve the charset by the specified name. The difference to {@link Charset#forName(String)}
   * is, that this method has no checked exceptions but only unchecked exceptions.
   *
   * @param sCharsetName
   *        The charset to be resolved. May neither be <code>null</code> nor empty.
   * @return The Charset object
   * @throws IllegalArgumentException
   *         If the charset could not be resolved.
   */
  @NonNull
  public static Charset getCharsetFromName (@NonNull @Nonempty final String sCharsetName)
  {
    ValueEnforcer.notNull (sCharsetName, "CharsetName");
    try
    {
      return Charset.forName (sCharsetName);
    }
    catch (final IllegalCharsetNameException ex)
    {
      // Not supported in any version
      throw new IllegalArgumentException ("Charset '" + sCharsetName + "' unsupported in Java", ex);
    }
    catch (final UnsupportedCharsetException ex)
    {
      // Unsupported on this platform
      throw new IllegalArgumentException ("Charset '" + sCharsetName + "' unsupported on this platform", ex);
    }
  }

  /**
   * Resolve the charset by the specified name. The difference to {@link Charset#forName(String)}
   * is, that this method throws no exceptions.
   *
   * @param sCharsetName
   *        The charset to be resolved. May be <code>null</code> or empty.
   * @return The Charset object or <code>null</code> if no such charset was found.
   */
  @Nullable
  public static Charset getCharsetFromNameOrNull (@Nullable final String sCharsetName)
  {
    return getCharsetFromNameOrDefault (sCharsetName, null);
  }

  /**
   * Resolve the charset by the specified name. The difference to {@link Charset#forName(String)}
   * is, that this method throws no exceptions.
   *
   * @param sCharsetName
   *        The charset to be resolved. May be <code>null</code> or empty.
   * @param aDefault
   *        the default charset to be returned if none is provided. May be <code>null</code>.
   * @return The Charset object or the provided default if no such charset was found.
   */
  @Nullable
  public static Charset getCharsetFromNameOrDefault (@Nullable final String sCharsetName,
                                                     @Nullable final Charset aDefault)
  {
    if (StringHelper.isNotEmpty (sCharsetName))
      try
      {
        return getCharsetFromName (sCharsetName);
      }
      catch (final IllegalArgumentException ex)
      {
        // Fall through
      }
    return aDefault;
  }

  /**
   * @return An immutable collection of all available charsets from the standard charset provider.
   */
  @NonNull
  @ReturnsMutableCopy
  public static Map <String, Charset> getAllCharsets ()
  {
    return new LinkedHashMap <> (ALL_CHARSETS);
  }

  /**
   * Convert the passed string from one charset to another.
   *
   * @param sText
   *        The text to convert. May be <code>null</code>.
   * @param aCurrentCharset
   *        The current charset of the text. May not be <code>null</code>.
   * @param aNewCharset
   *        The target charset. May not be <code>null</code>.
   * @return <code>null</code> if the input text is <code>null</code>, the converted string
   *         otherwise.
   */
  @Nullable
  public static String getAsStringInOtherCharset (@Nullable final String sText,
                                                  @NonNull final Charset aCurrentCharset,
                                                  @NonNull final Charset aNewCharset)
  {
    ValueEnforcer.notNull (aCurrentCharset, "CurrentCharset");
    ValueEnforcer.notNull (aNewCharset, "NewCharset");

    if (sText == null || aCurrentCharset.equals (aNewCharset))
      return sText;

    return new String (sText.getBytes (aCurrentCharset), aNewCharset);
  }

  @Nonnegative
  private static int _getUTF8ByteCount (@NonNull final CharSequence aChars)
  {
    int nCount = 0;
    final int nLen = aChars.length ();
    for (int i = 0; i < nLen; ++i)
      nCount += getUTF8ByteCount (aChars.charAt (i));
    return nCount;
  }

  /**
   * Get the number of bytes necessary to represent the passed string as an UTF-8 string.
   *
   * @param s
   *        The string to count the length. May be <code>null</code> or empty.
   * @return A non-negative value.
   */
  @Nonnegative
  public static int getUTF8ByteCount (@Nullable final String s)
  {
    return s == null ? 0 : _getUTF8ByteCount (s);
  }

  /**
   * Get the number of bytes necessary to represent the passed char array as an UTF-8 string.
   *
   * @param aChars
   *        The characters to count the length. May be <code>null</code> or empty.
   * @return A non-negative value.
   */
  @Nonnegative
  public static int getUTF8ByteCount (final char @Nullable [] aChars)
  {
    return aChars == null ? 0 : _getUTF8ByteCount (CharBuffer.wrap (aChars));
  }

  /**
   * Get the number of bytes necessary to represent the passed character as UTF-8.
   *
   * @param c
   *        The character to be evaluated.
   * @return A non-negative value.
   */
  @Nonnegative
  public static int getUTF8ByteCount (final char c)
  {
    return getUTF8ByteCount ((int) c);
  }

  /**
   * Get the number of bytes necessary to represent the passed character.
   *
   * @param c
   *        The character to be evaluated.
   * @return A non-negative value.
   */
  @Nonnegative
  public static int getUTF8ByteCount (@Nonnegative final int c)
  {
    ValueEnforcer.isBetweenInclusive (c, "c", Character.MIN_VALUE, Character.MAX_VALUE);

    // Source: http://icu-project.org/apiref/icu4c/utf8_8h_source.html
    if (c <= 0x7f)
      return 1;
    if (c <= 0x7ff)
      return 2;
    if (c <= 0xd7ff)
      return 3;

    // It's a surrogate - a surrogate pair takes 4 bytes in UTF-8, so each half counts 2
    if (c <= 0xdfff)
      return 2;

    return 3;
  }

  /**
   * A wrapper that has an {@link InputStream}, an optional Unicode BOM as {@link EUnicodeBOM} and
   * an optional {@link Charset}.
   *
   * @author Philip Helger
   */
  @NotThreadSafe
  public static final class InputStreamAndCharset implements IHasInputStream
  {
    private final InputStream m_aIS;
    private final EUnicodeBOM m_eBOM;
    private final Charset m_aCharset;

    /**
     * Constructor.
     *
     * @param aIS
     *        The input stream. May not be <code>null</code>.
     * @param eBOM
     *        The detected Unicode BOM. May be <code>null</code>.
     * @param aCharset
     *        The detected charset. May be <code>null</code>.
     */
    public InputStreamAndCharset (@NonNull @WillNotClose final InputStream aIS,
                                  @Nullable final EUnicodeBOM eBOM,
                                  @Nullable final Charset aCharset)
    {
      m_aIS = aIS;
      m_eBOM = eBOM;
      m_aCharset = aCharset;
    }

    /**
     * @return The input stream. Never <code>null</code>.
     */
    @NonNull
    public InputStream getInputStream ()
    {
      return m_aIS;
    }

    /**
     * @return <code>false</code> because the input stream can only be read once.
     */
    public boolean isReadMultiple ()
    {
      return false;
    }

    /**
     * @return The detected Unicode BOM. May be <code>null</code> if none was found.
     */
    @Nullable
    public EUnicodeBOM getBOM ()
    {
      return m_eBOM;
    }

    /**
     * @return <code>true</code> if a Unicode BOM was detected, <code>false</code> otherwise.
     */
    public boolean hasBOM ()
    {
      return m_eBOM != null;
    }

    /**
     * @return The detected charset from the BOM. May be <code>null</code>.
     */
    @Nullable
    public Charset getCharset ()
    {
      return m_aCharset;
    }

    /**
     * @return <code>true</code> if a charset was detected from the BOM, <code>false</code>
     *         otherwise.
     */
    public boolean hasCharset ()
    {
      return m_aCharset != null;
    }

    /**
     * Get the detected charset or the provided fallback.
     *
     * @param aFallbackCharset
     *        The fallback charset to use. May be <code>null</code>.
     * @return The detected charset or the fallback charset.
     */
    @Nullable
    public Charset getCharset (@Nullable final Charset aFallbackCharset)
    {
      return m_aCharset != null ? m_aCharset : aFallbackCharset;
    }
  }

  /**
   * If a BOM is present in the {@link InputStream} it is read and if possible the charset is
   * automatically determined from the BOM.
   *
   * @param aIS
   *        The input stream to use. May not be <code>null</code>.
   * @return Never <code>null</code>. Always use the input stream contained in the returned object
   *         and never the one passed in as a parameter, because the returned IS is a push-back
   *         InputStream that has a couple of bytes already buffered!
   */
  @NonNull
  public static InputStreamAndCharset getInputStreamAndCharsetFromBOM (@NonNull @WillNotClose final InputStream aIS)
  {
    ValueEnforcer.notNull (aIS, "InputStream");

    // Check for BOM
    final int nMaxBOMBytes = EUnicodeBOM.getMaximumByteCount ();
    @WillNotClose
    final NonBlockingPushbackInputStream aPIS = new NonBlockingPushbackInputStream (StreamHelper.getBuffered (aIS),
                                                                                    nMaxBOMBytes);
    try
    {
      // Try to read as many bytes as necessary to determine all supported BOMs
      final byte [] aBOM = new byte [nMaxBOMBytes];
      // Read in a loop, because a single read may return fewer bytes than available
      final int nReadBOMBytes = aPIS.readNBytes (aBOM, 0, nMaxBOMBytes);
      EUnicodeBOM eBOM = null;
      Charset aDeterminedCharset = null;
      if (nReadBOMBytes > 0)
      {
        // Some byte BOMs were read - determine
        eBOM = EUnicodeBOM.getFromBytesOrNull (ArrayHelper.getCopy (aBOM, 0, nReadBOMBytes));
        if (eBOM == null)
        {
          // Unread the whole BOM
          aPIS.unread (aBOM, 0, nReadBOMBytes);
          // aDeterminedCharset stays null
        }
        else
        {
          if (LOGGER.isDebugEnabled ())
            LOGGER.debug ("Found " + eBOM + " on " + aIS.getClass ().getName ());

          // Unread the unnecessary parts of the BOM
          final int nBOMBytes = eBOM.getByteCount ();
          if (nBOMBytes < nReadBOMBytes)
            aPIS.unread (aBOM, nBOMBytes, nReadBOMBytes - nBOMBytes);

          // Use the Charset of the BOM - maybe null!
          aDeterminedCharset = eBOM.getCharset ();
        }
      }
      return new InputStreamAndCharset (aPIS, eBOM, aDeterminedCharset);
    }
    catch (final IOException ex)
    {
      LOGGER.error ("Failed to determine BOM", ex);
      // Close only in case of Exception!
      StreamHelper.close (aPIS);
      throw new UncheckedIOException (ex);
    }
  }

  /**
   * Create an {@link InputStreamReader} that detects the charset from a potential Unicode BOM in
   * the input stream.
   *
   * @param aIS
   *        The input stream to read from. May not be <code>null</code>.
   * @param aFallbackCharset
   *        The charset to use if no BOM is detected. May not be <code>null</code>.
   * @return A non-<code>null</code> {@link InputStreamReader} using the detected or fallback
   *         charset.
   */
  @NonNull
  public static InputStreamReader getReaderByBOM (@NonNull @WillCloseWhenClosed final InputStream aIS,
                                                  @NonNull final Charset aFallbackCharset)
  {
    ValueEnforcer.notNull (aIS, "InputStream");
    ValueEnforcer.notNull (aFallbackCharset, "FallbackCharset");

    // Determine BOM/Charset
    final InputStreamAndCharset aISAndBOM = getInputStreamAndCharsetFromBOM (aIS);

    // Create the reader with the current position of the InputStream and the
    // correct charset
    final Charset aEffectiveCharset = aISAndBOM.getCharset (aFallbackCharset);

    // As IS and Charset cannot be null the return is non-null
    return StreamHelper.createReader (aISAndBOM.getInputStream (), aEffectiveCharset);
  }
}
