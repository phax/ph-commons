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
package com.helger.base.codec.impl;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.charset.CharsetHelper;
import com.helger.base.codec.DecodeException;
import com.helger.base.codec.EncodeException;
import com.helger.base.codec.ICodec;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.string.StringEncoding;
import com.helger.base.string.StringHelper;

/**
 * Implements methods common to all codecs defined in RFC 1522.
 * <p>
 * <a href="http://www.ietf.org/rfc/rfc1522.txt">RFC 1522</a> describes techniques to allow the
 * encoding of non-ASCII text in various portions of a RFC 822 [2] message header, in a manner which
 * is unlikely to confuse existing message handling software.
 * <p>
 * This class is immutable and thread-safe.
 *
 * @see <a href="http://www.ietf.org/rfc/rfc1522.txt">MIME (Multipurpose Internet Mail Extensions)
 *      Part Two: Message Header Extensions for Non-ASCII Text</a>
 */
@Immutable
public abstract class AbstractRFC1522Codec implements ICodec <String>
{
  /** Separator. */
  protected static final char SEP = '?';

  /** Prefix. */
  protected static final String PREFIX = "=?";

  /** Postfix. */
  protected static final String POSTFIX = "?=";

  /**
   * The default charset used for string decoding and encoding.
   */
  private final Charset m_aCharset;

  /**
   * Constructor which allows for the selection of a default charset
   *
   * @param aCharset
   *        the default string charset to use.
   */
  protected AbstractRFC1522Codec (@NonNull final Charset aCharset)
  {
    m_aCharset = ValueEnforcer.notNull (aCharset, "Charset");
  }

  /**
   * @return The charset used for string decoding and encoding. Never <code>null</code>.
   */
  @NonNull
  public Charset getCharset ()
  {
    return m_aCharset;
  }

  /**
   * Returns the codec name (referred to as encoding in the RFC 1522).
   *
   * @return name of the codec
   */
  @NonNull
  @Nonempty
  protected abstract String getRFC1522Encoding ();

  @ReturnsMutableCopy
  protected abstract byte @Nullable [] getEncoded (final byte @Nullable [] aDecodedBuffer,
                                                   @Nonnegative final int nOfs,
                                                   @Nonnegative final int nLen);

  @ReturnsMutableCopy
  protected abstract byte @Nullable [] getDecoded (final byte @Nullable [] aEncodedBuffer,
                                                   @Nonnegative final int nOfs,
                                                   @Nonnegative final int nLen);

  /**
   * Applies an RFC 1522 compliant encoding scheme to the given string of text with the given
   * charset.
   * <p>
   * This method constructs the "encoded-word" header common to all the RFC 1522 codecs and then
   * invokes #getEncoded(byte []) method of a concrete class to perform the specific encoding.
   *
   * @param sText
   *        a string to encode
   * @return RFC 1522 compliant "encoded-word"
   * @throws EncodeException
   *         thrown if there is an error condition during the Encoding process.
   * @see <a href= "http://download.oracle.com/javase/6/docs/api/java/nio/charset/Charset.html">
   *      Standard charsets</a>
   */
  @Nullable
  public String getEncoded (@Nullable final String sText)
  {
    if (sText == null)
      return null;

    final byte [] aDecodedBuffer = sText.getBytes (m_aCharset);
    final byte [] aEncodedData = getEncoded (aDecodedBuffer, 0, aDecodedBuffer.length);

    final StringBuilder aSB = new StringBuilder ();
    aSB.append (PREFIX)
       .append (m_aCharset.name ())
       .append (SEP)
       .append (getRFC1522Encoding ())
       .append (SEP)
       .append (StringEncoding.decodeBytesToChars (aEncodedData, StandardCharsets.US_ASCII))
       .append (POSTFIX);
    return aSB.toString ();
  }

  /**
   * Applies an RFC 1522 compliant decoding scheme to the given string of text.
   * <p>
   * This method processes the "encoded-word" header common to all the RFC 1522 codecs and then
   * invokes #getDecoded(byte []) method of a concrete class to perform the specific decoding.
   *
   * @param sEncodedText
   *        a string to decode
   * @return A new decoded String or {@code null} if the input is {@code null}.
   * @throws DecodeException
   *         thrown if there is an error condition during the decoding process.
   */
  @Nullable
  public String getDecoded (@Nullable final String sEncodedText)
  {
    if (sEncodedText == null)
      return null;

    if (!sEncodedText.startsWith (PREFIX))
      throw new DecodeException ("RFC 1522 violation: malformed encoded content. Prefix missing.");
    if (!sEncodedText.endsWith (POSTFIX))
      throw new DecodeException ("RFC 1522 violation: malformed encoded content. Postfix missing.");
    // Prefix and postfix may overlap, as in "=?="
    if (sEncodedText.length () < PREFIX.length () + POSTFIX.length ())
      throw new DecodeException ("RFC 1522 violation: malformed encoded content. Content too short.");

    int nFrom = PREFIX.length ();
    final int nTerminator = sEncodedText.length () - POSTFIX.length ();

    // Read charset
    int nTo = sEncodedText.indexOf (SEP, nFrom);
    if (nTo == nTerminator)
      throw new DecodeException ("RFC 1522 violation: charset token not found");
    final String sDestCharset = sEncodedText.substring (nFrom, nTo);
    if (StringHelper.isEmpty (sDestCharset))
      throw new DecodeException ("RFC 1522 violation: charset not specified");
    final Charset aDestCharset = CharsetHelper.getCharsetFromNameOrNull (sDestCharset);
    if (aDestCharset == null)
      throw new DecodeException ("Failed to resolve charset '" + sDestCharset + "'");

    // Read encoding
    nFrom = nTo + 1;
    nTo = sEncodedText.indexOf (SEP, nFrom);
    if (nTo == nTerminator)
      throw new DecodeException ("RFC 1522 violation: encoding token not found");
    final String sEncoding = sEncodedText.substring (nFrom, nTo);
    if (!getRFC1522Encoding ().equalsIgnoreCase (sEncoding))
      throw new DecodeException ("This codec cannot decode '" + sEncoding + "' encoded content");

    // Read encoded data
    nFrom = nTo + 1;
    nTo = sEncodedText.indexOf (SEP, nFrom);
    final byte [] aEncodedBytes = sEncodedText.substring (nFrom, nTo).getBytes (StandardCharsets.US_ASCII);
    final byte [] aDecodedBytes = getDecoded (aEncodedBytes, 0, aEncodedBytes.length);
    if (aDecodedBytes == null)
      throw new DecodeException ("RFC 1522 violation: failed to decode the encoded data");
    return new String (aDecodedBytes, aDestCharset);
  }
}
