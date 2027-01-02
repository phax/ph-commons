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
package com.helger.datetime.format;

import java.text.DateFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.string.StringCount;
import com.helger.base.string.StringReplace;
import com.helger.cache.impl.ProviderCache;
import com.helger.cache.impl.ProviderCacheBuilder;
import com.helger.datetime.EDTType;

/**
 * Create common {@link DateTimeFormatter} objects used for printing and parsing date and time
 * objects.
 *
 * @author Philip Helger
 */
@Immutable
public final class PDTFormatter
{
  /**
   * Internal cache key for {@link LocalizedDateFormatCache}.
   *
   * @author Philip Helger
   */
  @Immutable
  public static final class CacheKey
  {
    private final EDTType m_eDTType;
    private final Locale m_aLocale;
    private final FormatStyle m_eStyle;
    private final EDTFormatterMode m_eMode;

    CacheKey (@NonNull final EDTType eDTType,
              @Nullable final Locale aLocale,
              @NonNull final FormatStyle eStyle,
              @NonNull final EDTFormatterMode eMode)
    {
      ValueEnforcer.notNull (eDTType, "DTType");
      ValueEnforcer.notNull (eStyle, "Style");
      ValueEnforcer.notNull (eMode, "Mode");
      m_eDTType = eDTType;
      // Ensure a non-null Locale is used - same as in DateFormat itself
      // Having this shortcut here meaning less cache entries that when having
      // "null" as a separate key
      m_aLocale = aLocale != null ? aLocale : Locale.getDefault (Locale.Category.FORMAT);
      m_eStyle = eStyle;
      m_eMode = eMode;
    }

    @Override
    public boolean equals (final Object o)
    {
      if (o == this)
        return true;
      if (o == null || !getClass ().equals (o.getClass ()))
        return false;
      final CacheKey rhs = (CacheKey) o;
      return m_eDTType.equals (rhs.m_eDTType) &&
             m_aLocale.equals (rhs.m_aLocale) &&
             m_eStyle.equals (rhs.m_eStyle) &&
             m_eMode == rhs.m_eMode;
    }

    @Override
    public int hashCode ()
    {
      return new HashCodeGenerator (this).append (m_eDTType)
                                         .append (m_aLocale)
                                         .append (m_eStyle)
                                         .append (m_eMode)
                                         .getHashCode ();
    }
  }

  /**
   * This class caches the compiled patterns for localized date and time formatter. Using e.g.
   * {@link DateTimeFormatter#ofLocalizedDate(java.time.format.FormatStyle)} is not an option
   * because the used "year of era", corresponding to pattern "y" makes problems. Instead "year"
   * with the pattern "u" must be used for best backwards compatibility.
   *
   * @author Philip Helger
   */
  @ThreadSafe
  public static final class LocalizedDateFormatCache extends ProviderCache <CacheKey, DateTimeFormatter>
  {
    /**
     * Default constructor initialising the cache with the pattern creation logic.
     */
    public LocalizedDateFormatCache ()
    {
      super (new ProviderCacheBuilder <CacheKey, DateTimeFormatter> ().name (LocalizedDateFormatCache.class.getName ())
                                                                      .maxSize (1_000)
                                                                      .valueProvider (aCacheKey -> {
               String sPattern = getSourcePattern (aCacheKey);

               // Change "year of era" to "year"
               sPattern = StringReplace.replaceAll (sPattern, 'y', 'u');

               if (false)
                 if (aCacheKey.m_eMode == EDTFormatterMode.PARSE && StringCount.getCharCount (sPattern, 'u') == 1)
                 {
                   // In Java 9, if CLDR mode is active, switch from a single "u" to
                   // "uuuu" (for parsing)
                   sPattern = StringReplace.replaceAll (sPattern, "u", "uuuu");
                 }

               if (aCacheKey.m_eMode == EDTFormatterMode.PARSE &&
                   "de".equals (aCacheKey.m_aLocale.getLanguage ()) &&
                   aCacheKey.m_eStyle == FormatStyle.MEDIUM)
               {
                 // Change from 2 required fields to 1
                 sPattern = StringReplace.replaceAll (sPattern, "dd", "d");
                 sPattern = StringReplace.replaceAll (sPattern, "MM", "M");
                 sPattern = StringReplace.replaceAll (sPattern, "HH", "H");
                 sPattern = StringReplace.replaceAll (sPattern, "mm", "m");
                 sPattern = StringReplace.replaceAll (sPattern, "ss", "s");
               }

               // And finally create the cached DateTimeFormatter
               // Default to strict - can be changed afterwards
               return DateTimeFormatterCache.getDateTimeFormatterStrict (sPattern);
             }));
    }

    /**
     * Get the source pattern for the given cache key.
     *
     * @param aKey
     *        The cache key containing date/time type, locale, style and mode. May not be
     *        <code>null</code>.
     * @return The source pattern string. Never <code>null</code>.
     */
    @NonNull
    public static String getSourcePattern (@NonNull final CacheKey aKey)
    {
      return switch (aKey.m_eDTType)
      {
        case LOCAL_TIME -> PDTFormatPatterns.getPatternTime (aKey.m_eStyle, aKey.m_aLocale);
        case OFFSET_TIME -> PDTFormatPatterns.getPatternTime (aKey.m_eStyle, aKey.m_aLocale) + " Z";
        case LOCAL_DATE -> PDTFormatPatterns.getPatternDate (aKey.m_eStyle, aKey.m_aLocale);
        case OFFSET_DATE -> PDTFormatPatterns.getPatternDate (aKey.m_eStyle, aKey.m_aLocale) + " Z";
        case LOCAL_DATE_TIME -> PDTFormatPatterns.getPatternDateTime (aKey.m_eStyle, aKey.m_aLocale);
        case OFFSET_DATE_TIME -> PDTFormatPatterns.getPatternDateTime (aKey.m_eStyle, aKey.m_aLocale) + " Z";
        case ZONED_DATE_TIME -> PDTFormatPatterns.getPatternDateTime (aKey.m_eStyle, aKey.m_aLocale) + " z";
        default -> throw new IllegalStateException ("Unsupported DTType " + aKey.m_eDTType);
      };
    }
  }

  /** By default the medium style is used */
  public static final FormatStyle DEFAULT_STYLE = FormatStyle.MEDIUM;
  private static final LocalizedDateFormatCache PARSER_CACHE = new LocalizedDateFormatCache ();

  @PresentForCodeCoverage
  private static final PDTFormatter INSTANCE = new PDTFormatter ();

  private PDTFormatter ()
  {}

  /**
   * Convert a {@link DateFormat} style constant to a {@link FormatStyle} enum value.
   *
   * @param nStyle
   *        The {@link DateFormat} style constant ({@link DateFormat#FULL}, {@link DateFormat#LONG},
   *        {@link DateFormat#MEDIUM} or {@link DateFormat#SHORT}).
   * @return The corresponding {@link FormatStyle}. Never <code>null</code>.
   * @throws IllegalArgumentException
   *         If an invalid style is passed.
   */
  @NonNull
  public static FormatStyle toFormatStyle (final int nStyle)
  {
    return switch (nStyle)
    {
      case DateFormat.FULL -> FormatStyle.FULL;
      case DateFormat.LONG -> FormatStyle.LONG;
      case DateFormat.MEDIUM -> FormatStyle.MEDIUM;
      case DateFormat.SHORT -> FormatStyle.SHORT;
      default -> throw new IllegalArgumentException ("Invalid style passed: " + nStyle);
    };
  }

  /**
   * Convert a {@link FormatStyle} enum value to a {@link DateFormat} style constant.
   *
   * @param eStyle
   *        The format style to convert. May not be <code>null</code>.
   * @return The corresponding {@link DateFormat} style constant.
   * @throws IllegalArgumentException
   *         If an unsupported style is passed.
   */
  public static int toDateStyle (@NonNull final FormatStyle eStyle)
  {
    return switch (eStyle)
    {
      case FULL -> DateFormat.FULL;
      case LONG -> DateFormat.LONG;
      case MEDIUM -> DateFormat.MEDIUM;
      case SHORT -> DateFormat.SHORT;
      default -> throw new IllegalArgumentException ("Unsupported style passed: " + eStyle);
    };
  }

  /**
   * Get the formatting/parsing pattern for the given date/time type, locale, style and mode.
   *
   * @param eDTType
   *        The date/time type. May not be <code>null</code>.
   * @param aLocale
   *        The locale to use. May be <code>null</code>.
   * @param eStyle
   *        The format style. May not be <code>null</code>.
   * @param eMode
   *        The formatter mode (print or parse). May not be <code>null</code>.
   * @return The pattern string. Never <code>null</code>.
   */
  @NonNull
  public static String getPattern (@NonNull final EDTType eDTType,
                                   @Nullable final Locale aLocale,
                                   @NonNull final FormatStyle eStyle,
                                   @NonNull final EDTFormatterMode eMode)
  {
    return LocalizedDateFormatCache.getSourcePattern (new CacheKey (eDTType, aLocale, eStyle, eMode));
  }

  /**
   * Assign the passed display locale to the passed date time formatter.
   *
   * @param aFormatter
   *        The formatter to be modified. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @return The modified date time formatter. Never <code>null</code>.
   */
  @NonNull
  public static DateTimeFormatter getWithLocale (@NonNull final DateTimeFormatter aFormatter,
                                                 @Nullable final Locale aDisplayLocale)
  {
    DateTimeFormatter ret = aFormatter;
    if (aDisplayLocale != null)
      ret = ret.withLocale (aDisplayLocale);
    return ret;
  }

  @NonNull
  private static DateTimeFormatter _getFormatter (@NonNull final CacheKey aCacheKey,
                                                  @Nullable final Locale aDisplayLocale)
  {
    final DateTimeFormatter aFormatter = PARSER_CACHE.getFromCache (aCacheKey);
    return getWithLocale (aFormatter, aDisplayLocale);
  }

  /**
   * Get the date formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created date formatter. Never <code>null</code>.
   * @since 8.5.6
   */
  @NonNull
  public static DateTimeFormatter getFormatterDate (@NonNull final FormatStyle eStyle,
                                                    @Nullable final Locale aDisplayLocale,
                                                    @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.LOCAL_DATE, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the date formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created date formatter. Never <code>null</code>.
   * @since 10.1.2
   */
  @NonNull
  public static DateTimeFormatter getFormatterOffsetDate (@NonNull final FormatStyle eStyle,
                                                          @Nullable final Locale aDisplayLocale,
                                                          @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.OFFSET_DATE, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the time formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created time formatter. Never <code>null</code>.
   * @since 8.5.6
   */
  @NonNull
  public static DateTimeFormatter getFormatterTime (@NonNull final FormatStyle eStyle,
                                                    @Nullable final Locale aDisplayLocale,
                                                    @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.LOCAL_TIME, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the time formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created time formatter. Never <code>null</code>.
   * @since 10.0.0
   */
  @NonNull
  public static DateTimeFormatter getFormatterOffsetTime (@NonNull final FormatStyle eStyle,
                                                          @Nullable final Locale aDisplayLocale,
                                                          @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.OFFSET_TIME, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the date time formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created date time formatter. Never <code>null</code>.
   * @since 8.5.6
   */
  @NonNull
  public static DateTimeFormatter getFormatterDateTime (@NonNull final FormatStyle eStyle,
                                                        @Nullable final Locale aDisplayLocale,
                                                        @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.LOCAL_DATE_TIME, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the date time formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created date time formatter. Never <code>null</code>.
   * @since 10.1.2
   */
  @NonNull
  public static DateTimeFormatter getFormatterOffsetDateTime (@NonNull final FormatStyle eStyle,
                                                              @Nullable final Locale aDisplayLocale,
                                                              @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.OFFSET_DATE_TIME, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the date time formatter for the passed locale.
   *
   * @param eStyle
   *        The format style to be used. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The display locale to be used. May be <code>null</code>.
   * @param eMode
   *        Print or parse? May not be <code>null</code>.
   * @return The created date time formatter. Never <code>null</code>.
   * @since 10.1.2
   */
  @NonNull
  public static DateTimeFormatter getFormatterZonedDateTime (@NonNull final FormatStyle eStyle,
                                                             @Nullable final Locale aDisplayLocale,
                                                             @NonNull final EDTFormatterMode eMode)
  {
    return _getFormatter (new CacheKey (EDTType.ZONED_DATE_TIME, aDisplayLocale, eStyle, eMode), aDisplayLocale);
  }

  /**
   * Get the {@link DateTimeFormatter} for the given pattern, using our default chronology.
   *
   * @param sPattern
   *        The pattern to be parsed
   * @return The formatter object.
   * @throws IllegalArgumentException
   *         If the pattern is illegal
   */
  @NonNull
  public static DateTimeFormatter getForPattern (@NonNull final String sPattern)
  {
    return getForPattern (sPattern, null);
  }

  /**
   * Get the STRICT {@link DateTimeFormatter} for the given pattern and locale, using our default
   * chronology.
   *
   * @param sPattern
   *        The pattern to be parsed
   * @param aDisplayLocale
   *        The locale to be used. May be <code>null</code>.
   * @return The formatter object.
   * @throws IllegalArgumentException
   *         If the pattern is illegal
   */
  @NonNull
  public static DateTimeFormatter getForPattern (@NonNull final String sPattern, @Nullable final Locale aDisplayLocale)
  {
    final DateTimeFormatter aDTF = DateTimeFormatterCache.getDateTimeFormatterStrict (sPattern);
    return getWithLocale (aDTF, aDisplayLocale);
  }
}
