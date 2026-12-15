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
package com.helger.http.header;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.CGlobal;
import com.helger.base.clone.ICloneable;
import com.helger.base.codec.impl.RFC2616Codec;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.state.EChange;
import com.helger.base.state.IClearable;
import com.helger.base.string.StringHelper;
import com.helger.base.string.StringImplode;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.ICommonsIterable;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsOrderedMap;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.datetime.helper.PDTFactory;
import com.helger.datetime.web.PDTWebDateHelper;
import com.helger.http.CHttpHeader;

/**
 * Abstracts HTTP header interface for external usage.<br>
 * Note: since version 9.1.8 (issue #11) the internal scheme changed and the original case is
 * stored. Older versions always stored the lower case header names. The implications are that the
 * casing of the first header is sustained. So if the first API call uses name "Foo" and the second
 * is "foo" they both refer to the same header name and "Foo" will be the name that is retrieved.
 *
 * @author Philip Helger
 * @since 9.0.0
 */
@NotThreadSafe
public class HttpHeaderMap implements
                           ICommonsIterable <Map.Entry <String, ICommonsList <String>>>,
                           ICloneable <HttpHeaderMap>,
                           IClearable
{
  /** The separator between key and value */
  public static final String SEPARATOR_KEY_VALUE = ": ";

  /**
   * Default quote if necessary: false (since v10)
   *
   * @deprecated Quoting the whole header value creates invalid HTTP header values for most structured
   *             headers (see RFC 9110, section 5.6.4). Only parameter values may be quoted - use
   *             {@link com.helger.mime.EMimeQuoting#QUOTED_STRING} or the parameters of
   *             {@link com.helger.mime.MimeType} for that, and RFC 8187 for non-ASCII parameter
   *             values.
   */
  @Deprecated (forRemoval = true, since = "12.9.3")
  public static final boolean DEFAULT_QUOTE_IF_NECESSARY = false;

  private static final Logger LOGGER = LoggerFactory.getLogger (HttpHeaderMap.class);

  private final ICommonsOrderedMap <String, ICommonsList <String>> m_aHeaders = new CommonsLinkedHashMap <> ();

  /**
   * Default constructor.
   */
  public HttpHeaderMap ()
  {}

  /**
   * Copy constructor.
   *
   * @param aOther
   *        Map to copy from. May not be <code>null</code>.
   */
  public HttpHeaderMap (@NonNull final HttpHeaderMap aOther)
  {
    ValueEnforcer.notNull (aOther, "Other");
    m_aHeaders.putAll (aOther.m_aHeaders);
  }

  @NonNull
  private static String _getUnifiedValue (@Nullable final String sValue, final boolean bQuoteIfNecessary)
  {
    final char [] aOneLiner;
    int nLineLength = 0;
    if (StringHelper.isNotEmpty (sValue))
    {
      // First replace special characters with space
      // Make sure to merge all consecutive chars to a single space
      final int nLen = sValue.length ();
      aOneLiner = new char [nLen];
      boolean bLastWasSpace = false;
      for (int i = 0; i < nLen; ++i)
      {
        final char c = sValue.charAt (i);
        if (Character.isWhitespace (c))
        {
          // Only merge whitespaces outside of values
          if (c == '\r' || c == '\n' || c == '\t')
          {
            if (!bLastWasSpace)
              aOneLiner[nLineLength++] = ' ';
          }
          else
            aOneLiner[nLineLength++] = c;
          bLastWasSpace = true;
        }
        else
        {
          aOneLiner[nLineLength++] = c;
          bLastWasSpace = false;
        }
      }
    }
    else
    {
      // Nothing to replace anyway
      aOneLiner = CGlobal.EMPTY_CHAR_ARRAY;
    }

    final char [] aQuoted;
    if (bQuoteIfNecessary)
    {
      if (RFC2616Codec.isToken (aOneLiner) || RFC2616Codec.isMaybeEncoded (aOneLiner))
      {
        // No need to quote
        aQuoted = aOneLiner;
      }
      else
      {
        // Quote is necessary
        aQuoted = new RFC2616Codec ().getEncoded (aOneLiner, 0, nLineLength);
        nLineLength = aQuoted.length;
      }
    }
    else
      aQuoted = aOneLiner;

    // to string
    final String ret = new String (aQuoted, 0, nLineLength);
    if (LOGGER.isDebugEnabled ())
    {
      if (!EqualsHelper.equals (sValue, ret))
        LOGGER.debug ("getUnifiedValue('" + sValue + "'," + bQuoteIfNecessary + ") resulted in '" + ret + "'");
    }
    return ret;
  }

  /**
   * Avoid having header values spanning multiple lines. This has been deprecated by RFC 7230 and
   * Jetty 9.3 refuses to parse these requests with HTTP 400 by default. The value is never quoted.
   * To quote parameter values use {@link com.helger.mime.EMimeQuoting#QUOTED_STRING} or the
   * parameters of {@link com.helger.mime.MimeType}. For non-ASCII parameter values see RFC 8187.
   *
   * @param sValue
   *        The source header value. May be <code>null</code>.
   * @return The unified header value without \r, \n and \t. Never <code>null</code>.
   */
  @NonNull
  public static String getUnifiedValue (@Nullable final String sValue)
  {
    return _getUnifiedValue (sValue, false);
  }

  /**
   * Avoid having header values spanning multiple lines. This has been deprecated by RFC 7230 and
   * Jetty 9.3 refuses to parse these requests with HTTP 400 by default.
   *
   * @param sValue
   *        The source header value. May be <code>null</code>.
   * @param bQuoteIfNecessary
   *        <code>true</code> if automatic quoting according to RFC 2616, chapter 2.2 should be used
   *        if necessary.
   * @return The unified header value without \r, \n and \t. Never <code>null</code>.
   * @since 9.3.6
   * @deprecated Quoting the whole header value creates invalid HTTP header values for most structured
   *             headers (see RFC 9110, section 5.6.4). Only parameter values may be quoted - use
   *             {@link com.helger.mime.EMimeQuoting#QUOTED_STRING} or the parameters of
   *             {@link com.helger.mime.MimeType} for that, and RFC 8187 for non-ASCII parameter
   *             values. Use {@link #getUnifiedValue(String)} instead.
   */
  @NonNull
  @Deprecated (forRemoval = true, since = "12.9.3")
  public static String getUnifiedValue (@Nullable final String sValue, final boolean bQuoteIfNecessary)
  {
    return _getUnifiedValue (sValue, bQuoteIfNecessary);
  }

  /**
   * Remove all contained headers.
   *
   * @return {@link EChange}.
   */
  @NonNull
  public EChange removeAll ()
  {
    return m_aHeaders.removeAll ();
  }

  @ReturnsMutableObject
  private Map.@Nullable Entry <String, ICommonsList <String>> _getHeaderEntryCaseInsensitive (@Nullable final String sName)
  {
    if (StringHelper.isNotEmpty (sName))
      for (final Map.Entry <String, ICommonsList <String>> aEntry : m_aHeaders.entrySet ())
        if (aEntry.getKey ().equalsIgnoreCase (sName))
          return aEntry;
    return null;
  }

  @Nullable
  @ReturnsMutableObject
  private ICommonsList <String> _getHeaderListCaseInsensitive (@Nullable final String sName)
  {
    final Map.Entry <String, ICommonsList <String>> aEntry = _getHeaderEntryCaseInsensitive (sName);
    return aEntry == null ? null : aEntry.getValue ();
  }

  @NonNull
  @ReturnsMutableObject
  private ICommonsList <String> _getOrCreateHeaderList (@NonNull @Nonempty final String sName)
  {
    ICommonsList <String> ret = _getHeaderListCaseInsensitive (sName);
    if (ret == null)
    {
      ret = new CommonsArrayList <> (2);
      m_aHeaders.put (sName, ret);
    }
    return ret;
  }

  @NonNull
  private EChange _setHeader (@NonNull @Nonempty final String sName, @NonNull final String sValue)
  {
    ValueEnforcer.notEmpty (sName, "Name");
    ValueEnforcer.notNull (sValue, "Value");

    if (LOGGER.isTraceEnabled ())
      LOGGER.trace ("Setting HTTP header: '" + sName + "' = '" + sValue + "'");
    return _getOrCreateHeaderList (sName).set (sValue);
  }

  @NonNull
  private EChange _addHeader (@NonNull @Nonempty final String sName, @NonNull final String sValue)
  {
    ValueEnforcer.notEmpty (sName, "Name");
    ValueEnforcer.notNull (sValue, "Value");

    if (LOGGER.isTraceEnabled ())
      LOGGER.trace ("Adding HTTP header: '" + sName + "' = '" + sValue + "'");
    return _getOrCreateHeaderList (sName).addObject (sValue);
  }

  /**
   * Set the passed header as is.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param sValue
   *        The value to be set. May be <code>null</code> in which case nothing happens.
   */
  public void setHeader (@NonNull @Nonempty final String sName, @Nullable final String sValue)
  {
    if (sValue != null)
      _setHeader (sName, sValue);
  }

  /**
   * Add the passed header as is.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param sValue
   *        The value to be set. May be <code>null</code> in which case nothing happens.
   */
  public void addHeader (@NonNull @Nonempty final String sName, @Nullable final String sValue)
  {
    if (sValue != null)
      _addHeader (sName, sValue);
  }

  /**
   * Convert a {@link ZonedDateTime} to a string suitable for use in HTTP date headers according to
   * RFC 822.
   *
   * @param aDT
   *        The date time to convert. May not be <code>null</code>.
   * @return The formatted date string. Never <code>null</code>.
   */
  @NonNull
  public static String getDateTimeAsString (@NonNull final ZonedDateTime aDT)
  {
    ValueEnforcer.notNull (aDT, "DateTime");

    // This method internally converts the date to UTC
    return PDTWebDateHelper.getAsStringRFC822 (aDT);
  }

  /**
   * Convert a {@link LocalDateTime} to a string suitable for use in HTTP date headers according to
   * RFC 822. Since 12.9.0 the local date time is interpreted in the default time zone - the same as
   * in {@link #setDateHeader(String, LocalDateTime)}.
   *
   * @param aLDT
   *        The local date time to convert. May not be <code>null</code>.
   * @return The formatted date string. Never <code>null</code>.
   */
  @NonNull
  public static String getDateTimeAsString (@NonNull final LocalDateTime aLDT)
  {
    ValueEnforcer.notNull (aLDT, "DateTime");

    return getDateTimeAsString (PDTFactory.createZonedDateTime (aLDT));
  }

  /**
   * Set the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param nMillis
   *        The milliseconds to set as a date.
   */
  public void setDateHeader (@NonNull @Nonempty final String sName, final long nMillis)
  {
    setDateHeader (sName, PDTFactory.createZonedDateTime (nMillis));
  }

  /**
   * Set the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param aLD
   *        The LocalDate to set as a date. The time is set to start of day. May not be
   *        <code>null</code>.
   */
  public void setDateHeader (@NonNull @Nonempty final String sName, @NonNull final LocalDate aLD)
  {
    setDateHeader (sName, PDTFactory.createZonedDateTime (aLD));
  }

  /**
   * Set the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param aLDT
   *        The LocalDateTime to set as a date. May not be <code>null</code>.
   */
  public void setDateHeader (@NonNull @Nonempty final String sName, @NonNull final LocalDateTime aLDT)
  {
    setDateHeader (sName, PDTFactory.createZonedDateTime (aLDT));
  }

  /**
   * Set the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param aDT
   *        The DateTime to set as a date. May not be <code>null</code>.
   */
  public void setDateHeader (@NonNull @Nonempty final String sName, @NonNull final ZonedDateTime aDT)
  {
    _setHeader (sName, getDateTimeAsString (aDT));
  }

  /**
   * Add the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param nMillis
   *        The milliseconds to set as a date.
   */
  public void addDateHeader (@NonNull @Nonempty final String sName, final long nMillis)
  {
    addDateHeader (sName, PDTFactory.createZonedDateTime (nMillis));
  }

  /**
   * Add the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param aLD
   *        The LocalDate to set as a date. The time is set to start of day. May not be
   *        <code>null</code>.
   */
  public void addDateHeader (@NonNull @Nonempty final String sName, @NonNull final LocalDate aLD)
  {
    addDateHeader (sName, PDTFactory.createZonedDateTime (aLD));
  }

  /**
   * Add the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param aLDT
   *        The LocalDateTime to set as a date. May not be <code>null</code>.
   */
  public void addDateHeader (@NonNull @Nonempty final String sName, @NonNull final LocalDateTime aLDT)
  {
    addDateHeader (sName, PDTFactory.createZonedDateTime (aLDT));
  }

  /**
   * Add the passed header as a date header.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param aDT
   *        The DateTime to set as a date. May not be <code>null</code>.
   */
  public void addDateHeader (@NonNull @Nonempty final String sName, @NonNull final ZonedDateTime aDT)
  {
    _addHeader (sName, getDateTimeAsString (aDT));
  }

  /**
   * Set the passed header as a number.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param nValue
   *        The value to be set. May not be <code>null</code>.
   */
  public void setIntHeader (@NonNull @Nonempty final String sName, final int nValue)
  {
    _setHeader (sName, Integer.toString (nValue));
  }

  /**
   * Add the passed header as a number.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param nValue
   *        The value to be set. May not be <code>null</code>.
   */
  public void addIntHeader (@NonNull @Nonempty final String sName, final int nValue)
  {
    _addHeader (sName, Integer.toString (nValue));
  }

  /**
   * Set the passed header as a number.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param nValue
   *        The value to be set. May not be <code>null</code>.
   */
  public void setLongHeader (@NonNull @Nonempty final String sName, final long nValue)
  {
    _setHeader (sName, Long.toString (nValue));
  }

  /**
   * Add the passed header as a number.
   *
   * @param sName
   *        Header name. May neither be <code>null</code> nor empty.
   * @param nValue
   *        The value to be set. May not be <code>null</code>.
   */
  public void addLongHeader (@NonNull @Nonempty final String sName, final long nValue)
  {
    _addHeader (sName, Long.toString (nValue));
  }

  /**
   * Set all headers from the passed map. Existing headers with the same name are overwritten.
   * Existing headers are not changed!
   *
   * @param aOther
   *        The header map to add. May not be <code>null</code>.
   */
  public void setAllHeaders (@NonNull final HttpHeaderMap aOther)
  {
    ValueEnforcer.notNull (aOther, "Other");
    // Don't use putAll for case sensitivity
    for (final Map.Entry <String, ICommonsList <String>> aEntry : aOther.m_aHeaders.entrySet ())
    {
      final String sKey = aEntry.getKey ();
      removeHeaders (sKey);
      for (final String sValue : aEntry.getValue ())
        addHeader (sKey, sValue);
    }
  }

  /**
   * Add all headers from the passed map. Existing headers with the same name are extended.
   *
   * @param aOther
   *        The header map to add. May not be <code>null</code>.
   */
  public void addAllHeaders (@NonNull final HttpHeaderMap aOther)
  {
    ValueEnforcer.notNull (aOther, "Other");
    for (final Map.Entry <String, ICommonsList <String>> aEntry : aOther.m_aHeaders.entrySet ())
    {
      final String sKey = aEntry.getKey ();
      for (final String sValue : aEntry.getValue ())
        addHeader (sKey, sValue);
    }
  }

  /**
   * @return A copy of all contained headers as an ordered map. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedMap <String, ICommonsList <String>> getAllHeaders ()
  {
    return m_aHeaders.getClone ();
  }

  /**
   * @return A copy of all contained header names. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <String> getAllHeaderNames ()
  {
    return m_aHeaders.copyOfKeySet ();
  }

  /**
   * Get all header values of a certain header name.
   *
   * @param sName
   *        The name to be searched.
   * @return The list with all matching values. Never <code>null</code> but maybe empty.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <String> getAllHeaderValues (@Nullable final String sName)
  {
    if (StringHelper.isNotEmpty (sName))
    {
      final ICommonsList <String> aValues = _getHeaderListCaseInsensitive (sName);
      if (aValues != null)
        return aValues.getClone ();
    }
    return new CommonsArrayList <> ();
  }

  /**
   * Get the first header value of a certain header name. The matching of the name happens case
   * insensitive.
   *
   * @param sName
   *        The name to be searched. May be <code>null</code>.
   * @return The first matching value or <code>null</code>.
   */
  @Nullable
  public String getFirstHeaderValue (@Nullable final String sName)
  {
    if (StringHelper.isNotEmpty (sName))
    {
      final ICommonsList <String> aValues = _getHeaderListCaseInsensitive (sName);
      if (aValues != null)
        return aValues.getFirstOrNull ();
    }
    return null;
  }

  /**
   * Get the header value as a combination of all contained values. The matching of the name happens
   * case insensitive.
   *
   * @param sName
   *        The header name to retrieve. May be <code>null</code>.
   * @param sDelimiter
   *        The delimiter to be used. May not be <code>null</code>.
   * @return <code>null</code> if no such header is contained.
   */
  @Nullable
  public String getHeaderCombined (@Nullable final String sName, @NonNull final String sDelimiter)
  {
    if (StringHelper.isNotEmpty (sName))
    {
      final ICommonsList <String> aValues = _getHeaderListCaseInsensitive (sName);
      if (aValues != null)
        return StringImplode.getImploded (sDelimiter, aValues);
    }
    return null;
  }

  /**
   * Check if headers with the specified name exist. The matching happens case insensitive.
   *
   * @param sName
   *        The header name to check. May be <code>null</code>.
   * @return <code>true</code> if at least one header with the specified name exists.
   */
  public boolean containsHeaders (@Nullable final String sName)
  {
    if (StringHelper.isEmpty (sName))
      return false;
    return _getHeaderListCaseInsensitive (sName) != null;
  }

  /**
   * Remove all header values where the name matches the provided filter.
   *
   * @param aNameFilter
   *        The name filter to be applied. May not be <code>null</code>.
   * @return {@link EChange}
   */
  @NonNull
  public EChange removeHeadersIf (@NonNull final Predicate <? super String> aNameFilter)
  {
    return m_aHeaders.removeIfKey (aNameFilter);
  }

  /**
   * Remove all header values with the provided name
   *
   * @param sName
   *        The name to be removed. May be <code>null</code>.
   * @return {@link EChange}
   */
  @NonNull
  public EChange removeHeaders (@Nullable final String sName)
  {
    if (StringHelper.isEmpty (sName))
      return EChange.UNCHANGED;

    final Map.Entry <String, ICommonsList <String>> aEntry = _getHeaderEntryCaseInsensitive (sName);
    if (aEntry != null)
      return m_aHeaders.removeObject (aEntry.getKey ());

    return EChange.UNCHANGED;
  }

  /**
   * Remove a specific header value from the header with the specified name. If the last value of a
   * header is removed, the entire header entry is removed.
   *
   * @param sName
   *        The header name. May be <code>null</code>.
   * @param sValue
   *        The header value to remove. May be <code>null</code>.
   * @return {@link EChange}
   */
  @NonNull
  public EChange removeHeader (@Nullable final String sName, @Nullable final String sValue)
  {
    final Map.Entry <String, ICommonsList <String>> aEntry = _getHeaderEntryCaseInsensitive (sName);
    final boolean bRemoved = aEntry != null && aEntry.getValue ().remove (sValue);
    if (bRemoved && aEntry.getValue ().isEmpty ())
    {
      // If the last value was removed, remove the whole header
      m_aHeaders.remove (aEntry.getKey ());
    }

    return EChange.valueOf (bRemoved);
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public Iterator <Map.Entry <String, ICommonsList <String>>> iterator ()
  {
    return m_aHeaders.entrySet ().iterator ();
  }

  /**
   * @return The number of contained header names.
   */
  @Nonnegative
  public int size ()
  {
    return m_aHeaders.size ();
  }

  /**
   * @return <code>true</code> if no headers are contained, <code>false</code> otherwise.
   */
  public boolean isEmpty ()
  {
    return m_aHeaders.isEmpty ();
  }

  /**
   * Invoke the provided consumer for every name/value pair.
   *
   * @param aConsumer
   *        Consumer with key and unified value to be invoked. May not be <code>null</code>.
   * @param bUnifyValue
   *        <code>true</code> to unify the values, <code>false</code> if not
   * @see #getUnifiedValue(String)
   * @since 9.3.6
   */
  public void forEachSingleHeader (@NonNull final BiConsumer <? super String, ? super String> aConsumer,
                                   final boolean bUnifyValue)
  {
    forEachSingleHeader (aConsumer, bUnifyValue, false);
  }

  /**
   * Invoke the provided consumer for every name/value pair.
   *
   * @param aConsumer
   *        Consumer with key and unified value to be invoked. May not be <code>null</code>.
   * @param bUnifyValue
   *        <code>true</code> to unify the values, <code>false</code> if not
   * @param bQuoteIfNecessary
   *        <code>true</code> to automatically quote values if it is necessary, <code>false</code>
   *        to not do it. This is only used, if "unify values" is <code>true</code>.
   * @see #getUnifiedValue(String, boolean)
   * @since 9.3.7
   * @deprecated Quoting the whole header value creates invalid HTTP header values (see
   *             {@link #getUnifiedValue(String, boolean)}). Use
   *             {@link #forEachSingleHeader(BiConsumer, boolean)} instead.
   */
  @Deprecated (forRemoval = true, since = "12.9.3")
  public void forEachSingleHeader (@NonNull final BiConsumer <? super String, ? super String> aConsumer,
                                   final boolean bUnifyValue,
                                   final boolean bQuoteIfNecessary)
  {
    for (final Map.Entry <String, ICommonsList <String>> aEntry : m_aHeaders.entrySet ())
    {
      final String sKey = aEntry.getKey ();
      for (final String sValue : aEntry.getValue ())
      {
        final String sUnifiedValue = bUnifyValue ? _getUnifiedValue (sValue, bQuoteIfNecessary) : sValue;
        aConsumer.accept (sKey, sUnifiedValue);
      }
    }
  }

  /**
   * Invoke the provided consumer for every header line.
   *
   * @param aConsumer
   *        Consumer with the assembled line to be invoked. May not be <code>null</code>.
   * @param bUnifyValue
   *        <code>true</code> to unify the values, <code>false</code> if not
   * @see #getUnifiedValue(String)
   * @since 9.3.6
   */
  public void forEachHeaderLine (@NonNull final Consumer <? super String> aConsumer, final boolean bUnifyValue)
  {
    forEachHeaderLine (aConsumer, bUnifyValue, false);
  }

  /**
   * Invoke the provided consumer for every header line.
   *
   * @param aConsumer
   *        Consumer with the assembled line to be invoked. May not be <code>null</code>.
   * @param bUnifyValue
   *        <code>true</code> to unify the values, <code>false</code> if not.
   * @param bQuoteIfNecessary
   *        <code>true</code> to automatically quote values if it is necessary, <code>false</code>
   *        to not do it. This is only used, if "unify values" is <code>true</code>.
   * @see #getUnifiedValue(String,boolean)
   * @since 9.3.7
   * @deprecated Quoting the whole header value creates invalid HTTP header values (see
   *             {@link #getUnifiedValue(String, boolean)}). Use
   *             {@link #forEachHeaderLine(Consumer, boolean)} instead.
   */
  @Deprecated (forRemoval = true, since = "12.9.3")
  public void forEachHeaderLine (@NonNull final Consumer <? super String> aConsumer,
                                 final boolean bUnifyValue,
                                 final boolean bQuoteIfNecessary)
  {
    for (final Map.Entry <String, ICommonsList <String>> aEntry : m_aHeaders.entrySet ())
    {
      final String sKey = aEntry.getKey ();
      for (final String sValue : aEntry.getValue ())
      {
        final String sHeaderLine = sKey +
                                   SEPARATOR_KEY_VALUE +
                                   (bUnifyValue ? _getUnifiedValue (sValue, bQuoteIfNecessary) : sValue);
        aConsumer.accept (sHeaderLine);
      }
    }
  }

  /**
   * Get all header lines as a list of strings.
   *
   * @param bUnifyValue
   *        <code>true</code> to unify the values, <code>false</code> if not
   * @return Never <code>null</code> but maybe an empty list.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <String> getAllHeaderLines (final boolean bUnifyValue)
  {
    return getAllHeaderLines (bUnifyValue, false);
  }

  /**
   * Get all header lines as a list of strings.
   *
   * @param bUnifyValue
   *        <code>true</code> to unify the values, <code>false</code> if not
   * @param bQuoteIfNecessary
   *        <code>true</code> to automatically quote values if it is necessary, <code>false</code>
   *        to not do it. This is only used, if "unify values" is <code>true</code>.
   * @return Never <code>null</code> but maybe an empty list.
   * @since 9.3.7
   * @deprecated Quoting the whole header value creates invalid HTTP header values (see
   *             {@link #getUnifiedValue(String, boolean)}). Use
   *             {@link #getAllHeaderLines(boolean)} instead.
   */
  @Deprecated (forRemoval = true, since = "12.9.3")
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <String> getAllHeaderLines (final boolean bUnifyValue, final boolean bQuoteIfNecessary)
  {
    final ICommonsList <String> ret = new CommonsArrayList <> ();
    forEachHeaderLine (ret::add, bUnifyValue, bQuoteIfNecessary);
    return ret;
  }

  /**
   * Set the "Content-Length" HTTP header.
   *
   * @param nLength
   *        The content length to set.
   */
  public void setContentLength (final long nLength)
  {
    _setHeader (CHttpHeader.CONTENT_LENGTH, Long.toString (nLength));
  }

  /**
   * Set the "Content-Type" HTTP header.
   *
   * @param sContentType
   *        The content type to set. May not be <code>null</code>.
   */
  public void setContentType (@NonNull final String sContentType)
  {
    _setHeader (CHttpHeader.CONTENT_TYPE, sContentType);
  }

  /**
   * @return A deep copy of this header map. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public HttpHeaderMap getClone ()
  {
    return new HttpHeaderMap (this);
  }

  /**
   * @return The HTTP header map in a different representation. Never <code>null</code> but maybe
   *         empty.
   * @since 10.0
   */
  @NonNull
  public Map <String, List <String>> getAsMapStringToListString ()
  {
    final Map <String, List <String>> ret = new HashMap <> ();
    // Don't unify here
    forEachSingleHeader ((k, v) -> ret.computeIfAbsent (k, k2 -> new ArrayList <> ()).add (v), false, false);
    return ret;
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final HttpHeaderMap rhs = (HttpHeaderMap) o;
    return m_aHeaders.equals (rhs.m_aHeaders);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_aHeaders).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Headers", m_aHeaders).getToString ();
  }
}
