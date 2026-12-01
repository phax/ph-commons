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
package com.helger.config.value.parser;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Consumer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.string.StringHelper;

/**
 * Parses human friendly byte size strings (e.g. <code>"512MB"</code>, <code>"1.5GiB"</code>,
 * <code>"1GiB 512MiB"</code>, <code>"100Mb"</code>) into a number of bytes.
 * <p>
 * <b>Format</b>
 * <ul>
 * <li>One or more <code>[+]&lt;number&gt;&lt;unit&gt;</code> segments, summed together</li>
 * <li>Each segment may carry an optional plus sign (<code>+</code>). Negative values are not
 * supported, so a minus sign (<code>-</code>) is rejected.</li>
 * <li>Whitespace between segments, between sign and number, and between number and unit is
 * permitted but not required</li>
 * <li>Unit suffixes are matched <b>case-sensitively</b>: an upper case <code>B</code> means bytes,
 * a lower case <code>b</code> means bits</li>
 * <li>The number may contain a decimal part (<code>"1.5GB"</code>). At least one digit is required
 * on each side of the decimal point.</li>
 * <li>A value consisting of a single number without a unit (<code>"1024"</code>) is interpreted as
 * bytes. Within a value with more than one segment, every segment needs a unit.</li>
 * <li>The same unit may appear more than once (the values are added)</li>
 * <li>The sum of all segments is calculated exactly and is then rounded down to whole bytes. It
 * must fit into a <code>long</code>.</li>
 * <li>Inputs longer than {@link #MAX_VALUE_LENGTH} characters are rejected without further
 * processing — this bounds the parser's work and mitigates denial-of-service / overflow attacks via
 * overly long configuration values</li>
 * </ul>
 * <b>Supported units</b>
 * <table>
 * <caption>Supported units</caption>
 * <tr>
 * <th>Suffix</th>
 * <th>Meaning</th>
 * <th>Bytes</th>
 * </tr>
 * <tr>
 * <td><code>B</code></td>
 * <td>byte</td>
 * <td>1</td>
 * </tr>
 * <tr>
 * <td><code>kB</code>, <code>MB</code>, <code>GB</code>, <code>TB</code>, <code>PB</code></td>
 * <td>kilobyte, megabyte, gigabyte, terabyte, petabyte (decimal, SI). <code>KB</code> is an alias
 * for <code>kB</code>.</td>
 * <td>10<sup>3</sup>, 10<sup>6</sup>, 10<sup>9</sup>, 10<sup>12</sup>, 10<sup>15</sup></td>
 * </tr>
 * <tr>
 * <td><code>KiB</code>, <code>MiB</code>, <code>GiB</code>, <code>TiB</code>,
 * <code>PiB</code></td>
 * <td>kibibyte, mebibyte, gibibyte, tebibyte, pebibyte (binary, IEC)</td>
 * <td>2<sup>10</sup>, 2<sup>20</sup>, 2<sup>30</sup>, 2<sup>40</sup>, 2<sup>50</sup></td>
 * </tr>
 * <tr>
 * <td><code>b</code></td>
 * <td>bit</td>
 * <td>1/8</td>
 * </tr>
 * <tr>
 * <td><code>kb</code>, <code>Mb</code>, <code>Gb</code>, <code>Tb</code>, <code>Pb</code></td>
 * <td>kilobit, megabit, gigabit, terabit, petabit (decimal, SI)</td>
 * <td>10<sup>3</sup>/8, 10<sup>6</sup>/8, 10<sup>9</sup>/8, 10<sup>12</sup>/8,
 * 10<sup>15</sup>/8</td>
 * </tr>
 * <tr>
 * <td><code>Kib</code>, <code>Mib</code>, <code>Gib</code>, <code>Tib</code>,
 * <code>Pib</code></td>
 * <td>kibibit, mebibit, gibibit, tebibit, pebibit (binary, IEC)</td>
 * <td>2<sup>10</sup>/8, 2<sup>20</sup>/8, 2<sup>30</sup>/8, 2<sup>40</sup>/8,
 * 2<sup>50</sup>/8</td>
 * </tr>
 * </table>
 * Any other spelling (e.g. <code>Kb</code>, <code>mb</code>, <code>gb</code>, <code>MiB</code>
 * written as <code>MIB</code>) is rejected.
 * <p>
 * <b>Examples</b>
 * <ul>
 * <li><code>"1024"</code> → 1024 bytes</li>
 * <li><code>"512MB"</code> → 512,000,000 bytes</li>
 * <li><code>"512MiB"</code> → 536,870,912 bytes</li>
 * <li><code>"1.5GiB"</code> → 1,610,612,736 bytes</li>
 * <li><code>"1GiB 512MiB"</code> → 1,610,612,736 bytes</li>
 * <li><code>"100Mb"</code> → 12,500,000 bytes</li>
 * <li><code>"1GB + 1B"</code> → 1,000,000,001 bytes</li>
 * </ul>
 *
 * @author Philip Helger
 * @since 12.9.1
 */
@Immutable
public final class ConfigByteSizeParser
{
  /**
   * The maximum accepted length of the input string. Values exceeding this length are rejected
   * without further processing to bound the parser's work and to mitigate denial-of-service /
   * overflow attacks via overly long configuration values.
   */
  public static final int MAX_VALUE_LENGTH = 100;

  private static final BigDecimal BITS_PER_BYTE = BigDecimal.valueOf (8);

  @PresentForCodeCoverage
  private static final ConfigByteSizeParser INSTANCE = new ConfigByteSizeParser ();

  private ConfigByteSizeParser ()
  {}

  private static void _onError (@Nullable final Consumer <String> aParseErrorHdl, @NonNull final String sMsg)
  {
    if (aParseErrorHdl != null)
      aParseErrorHdl.accept (sMsg);
  }

  private static boolean _isDigit (final char c)
  {
    return c >= '0' && c <= '9';
  }

  /**
   * Resolve a unit suffix to the number of bits it represents. Bits are used, so that every unit
   * can be expressed as a whole number.
   *
   * @param sUnit
   *        The unit as provided. Case sensitive.
   * @return <code>0</code> if the unit is unknown.
   */
  private static long _getBitsPerUnit (@NonNull final String sUnit)
  {
    return switch (sUnit)
    {
      case "B" -> 8L;
      case "kB", "KB" -> 8L * 1_000L;
      case "MB" -> 8L * 1_000_000L;
      case "GB" -> 8L * 1_000_000_000L;
      case "TB" -> 8L * 1_000_000_000_000L;
      case "PB" -> 8L * 1_000_000_000_000_000L;
      case "KiB" -> 8L << 10;
      case "MiB" -> 8L << 20;
      case "GiB" -> 8L << 30;
      case "TiB" -> 8L << 40;
      case "PiB" -> 8L << 50;
      case "b" -> 1L;
      case "kb" -> 1_000L;
      case "Mb" -> 1_000_000L;
      case "Gb" -> 1_000_000_000L;
      case "Tb" -> 1_000_000_000_000L;
      case "Pb" -> 1_000_000_000_000_000L;
      case "Kib" -> 1L << 10;
      case "Mib" -> 1L << 20;
      case "Gib" -> 1L << 30;
      case "Tib" -> 1L << 40;
      case "Pib" -> 1L << 50;
      default -> 0L;
    };
  }

  /**
   * Parse a byte size string. Equivalent to {@link #parseByteSize(String, Consumer)} with a
   * <code>null</code> error handler — i.e. parse failures are reported only via a <code>null</code>
   * return value.
   *
   * @param sValue
   *        The value to parse. May be <code>null</code>.
   * @return <code>null</code> if the input is <code>null</code>, blank, or malformed; otherwise the
   *         parsed number of bytes.
   */
  @Nullable
  public static Long parseByteSize (@Nullable final String sValue)
  {
    return parseByteSize (sValue, null);
  }

  /**
   * Parse a byte size string. The format is described in the class JavaDoc.
   * <p>
   * A <code>null</code> or blank input returns <code>null</code> without invoking the error handler
   * — that case is treated as "no value", not "invalid value". Any other parse failure invokes the
   * error handler (if non-<code>null</code>) with a descriptive message and returns
   * <code>null</code>.
   *
   * @param sValue
   *        The value to parse. May be <code>null</code>.
   * @param aParseErrorHdl
   *        Invoked once with a descriptive message if parsing fails. May be <code>null</code> in
   *        which case parse failures are silent.
   * @return <code>null</code> if the input is <code>null</code>, blank, or malformed; otherwise the
   *         parsed number of bytes.
   */
  @Nullable
  public static Long parseByteSize (@Nullable final String sValue, @Nullable final Consumer <String> aParseErrorHdl)
  {
    if (StringHelper.isEmpty (sValue))
      return null;

    if (sValue.length () > MAX_VALUE_LENGTH)
    {
      _onError (aParseErrorHdl,
                "Byte size value is too long (" +
                                sValue.length () +
                                " characters, maximum is " +
                                MAX_VALUE_LENGTH +
                                ")");
      return null;
    }

    final String sTrimmed = sValue.trim ();
    final int nLen = sTrimmed.length ();
    if (nLen == 0)
      return null;

    // Sum of all segments in bits
    BigDecimal aTotalBits = BigDecimal.ZERO;
    int nSegments = 0;
    // The number of a segment without a unit - only allowed if it is the only segment
    String sBareNumber = null;
    int nIdx = 0;

    while (nIdx < nLen)
    {
      // Skip whitespace before the next segment
      while (nIdx < nLen && Character.isWhitespace (sTrimmed.charAt (nIdx)))
        nIdx++;
      if (nIdx >= nLen)
        break;

      if (sBareNumber != null)
      {
        _onError (aParseErrorHdl, "Missing unit suffix after number '" + sBareNumber + "' in '" + sValue + "'");
        return null;
      }

      // Optional per-segment plus sign
      final char cSign = sTrimmed.charAt (nIdx);
      if (cSign == '-')
      {
        _onError (aParseErrorHdl, "Negative byte sizes are not supported in '" + sValue + "'");
        return null;
      }
      if (cSign == '+')
      {
        nIdx++;

        // Optional whitespace between sign and number
        while (nIdx < nLen && Character.isWhitespace (sTrimmed.charAt (nIdx)))
          nIdx++;

        if (nIdx >= nLen)
        {
          _onError (aParseErrorHdl, "Trailing sign '" + cSign + "' without a number in '" + sValue + "'");
          return null;
        }
      }

      // Read the numeric part - digits with an optional decimal part
      final int nNumStart = nIdx;
      while (nIdx < nLen && _isDigit (sTrimmed.charAt (nIdx)))
        nIdx++;

      if (nIdx == nNumStart)
      {
        _onError (aParseErrorHdl,
                  "Expected a digit at position " + nIdx + " but found '" + sTrimmed.charAt (nIdx) + "' in '" + sValue + "'");
        return null;
      }

      if (nIdx < nLen && sTrimmed.charAt (nIdx) == '.')
      {
        nIdx++;
        final int nFractionStart = nIdx;
        while (nIdx < nLen && _isDigit (sTrimmed.charAt (nIdx)))
          nIdx++;

        if (nIdx == nFractionStart)
        {
          _onError (aParseErrorHdl, "Expected a digit after the decimal point at position " + nIdx + " in '" + sValue + "'");
          return null;
        }
      }

      final String sNumber = sTrimmed.substring (nNumStart, nIdx);
      final BigDecimal aNumber = new BigDecimal (sNumber);

      // Optional whitespace between number and unit
      while (nIdx < nLen && Character.isWhitespace (sTrimmed.charAt (nIdx)))
        nIdx++;

      // Read the unit
      final int nUnitStart = nIdx;
      while (nIdx < nLen && Character.isLetter (sTrimmed.charAt (nIdx)))
        nIdx++;

      final long nBitsPerUnit;
      if (nIdx == nUnitStart)
      {
        if (nSegments > 0 || (nIdx < nLen && !Character.isWhitespace (sTrimmed.charAt (nIdx))))
        {
          _onError (aParseErrorHdl, "Missing unit suffix after number '" + sNumber + "' in '" + sValue + "'");
          return null;
        }

        // A number without a unit means bytes - remember it, in case another segment follows
        sBareNumber = sNumber;
        nBitsPerUnit = 8;
      }
      else
      {
        // Resolve the unit
        final String sUnit = sTrimmed.substring (nUnitStart, nIdx);
        nBitsPerUnit = _getBitsPerUnit (sUnit);
        if (nBitsPerUnit == 0)
        {
          _onError (aParseErrorHdl, "Unknown byte size unit '" + sUnit + "' in '" + sValue + "'");
          return null;
        }
      }

      aTotalBits = aTotalBits.add (aNumber.multiply (BigDecimal.valueOf (nBitsPerUnit)));
      nSegments++;
    }

    if (nSegments == 0)
    {
      _onError (aParseErrorHdl, "No byte size components found in '" + sValue + "'");
      return null;
    }

    final BigDecimal aTotalBytes = aTotalBits.divide (BITS_PER_BYTE).setScale (0, RoundingMode.DOWN);
    try
    {
      return Long.valueOf (aTotalBytes.longValueExact ());
    }
    catch (final ArithmeticException ex)
    {
      _onError (aParseErrorHdl, "Byte size " + aTotalBytes.toPlainString () + " in '" + sValue + "' is out of range");
      return null;
    }
  }
}
