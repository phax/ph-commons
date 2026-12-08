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
package com.helger.config;

import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.misc.ChangeNextMajorRelease;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.concurrent.SimpleReadWriteLock;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.collection.commons.CommonsHashSet;
import com.helger.collection.commons.ICommonsSet;

/**
 * Helper class for configuration keys. A valid configuration key consists of dot separated parts
 * made of lower case ASCII letters, digits, <code>_</code> and <code>-</code>. It starts with a
 * letter, has no dot at the start or at the end, contains no <code>..</code> and is at most
 * {@link #KEY_MAX_LENGTH} characters long - e.g. <code>ui.help.extended</code> or
 * <code>datatables.page-size</code>. See {@link #KEY_REGEX}.<br>
 * The unified version of a key is trimmed and lower cased, so that keys are case insensitive.
 * <p>
 * Currently invalid keys only lead to a warning (see {@link #warnOnceOnInvalidKey(String, String)}).
 * In the next major version they will be rejected.
 *
 * @author Philip Helger
 * @since 12.9.2
 */
@ThreadSafe
public final class ConfigKeyHelper
{
  /** The maximum length of a configuration key */
  public static final int KEY_MAX_LENGTH = 255;

  /**
   * The regular expression a valid configuration key must match: dot separated parts consisting of
   * lower case ASCII letters, digits, <code>_</code> and <code>-</code>, starting with a letter. The
   * check itself is implemented without a regular expression.
   */
  public static final String KEY_REGEX = "[a-z][a-z0-9_-]*(\\.[a-z0-9_-]+)*";

  private static final Logger LOGGER = LoggerFactory.getLogger (ConfigKeyHelper.class);

  private static final SimpleReadWriteLock RW_LOCK = new SimpleReadWriteLock ();
  @GuardedBy ("RW_LOCK")
  private static final ICommonsSet <String> WARNED_KEYS = new CommonsHashSet <> ();

  @PresentForCodeCoverage
  private static final ConfigKeyHelper INSTANCE = new ConfigKeyHelper ();

  private ConfigKeyHelper ()
  {}

  private static boolean _isLowerCaseLetter (final char c)
  {
    return c >= 'a' && c <= 'z';
  }

  private static boolean _isPartChar (final char c)
  {
    return _isLowerCaseLetter (c) || (c >= '0' && c <= '9') || c == '_' || c == '-';
  }

  /**
   * Check if the provided key is a valid configuration key as it is - without trimming and without
   * lower casing. See the class description for the rules.
   *
   * @param sKey
   *        The key to check. May be <code>null</code>.
   * @return <code>true</code> if the key is valid, <code>false</code> if it is <code>null</code>,
   *         empty, longer than {@link #KEY_MAX_LENGTH} characters or does not match
   *         {@link #KEY_REGEX}.
   * @see #getUnifiedKey(String)
   */
  public static boolean isValidKey (@Nullable final String sKey)
  {
    if (sKey == null)
      return false;
    final int nLen = sKey.length ();
    if (nLen == 0 || nLen > KEY_MAX_LENGTH)
      return false;

    if (!_isLowerCaseLetter (sKey.charAt (0)))
      return false;

    // true if the previous character was a dot
    boolean bAfterDot = false;
    for (int nIndex = 1; nIndex < nLen; ++nIndex)
    {
      final char c = sKey.charAt (nIndex);
      if (c == '.')
      {
        // No ".."
        if (bAfterDot)
          return false;
        bAfterDot = true;
      }
      else
      {
        if (!_isPartChar (c))
          return false;
        bAfterDot = false;
      }
    }
    // No dot at the end
    return !bAfterDot;
  }

  /**
   * Get the unified version of the provided configuration key. The key is trimmed and lower cased
   * with {@link Locale#ROOT}.
   *
   * @param sKey
   *        The key to unify. May be <code>null</code>.
   * @return <code>null</code> if the key is <code>null</code> or if the trimmed and lower cased key
   *         is not valid according to {@link #isValidKey(String)}.
   */
  @Nullable
  public static String getUnifiedKey (@Nullable final String sKey)
  {
    if (sKey == null)
      return null;
    final String ret = sKey.trim ().toLowerCase (Locale.ROOT);
    return isValidKey (ret) ? ret : null;
  }

  /**
   * Get the unified version of the provided configuration key or throw an exception.
   *
   * @param sKey
   *        The key to unify. May be <code>null</code>.
   * @return The unified key. Never <code>null</code>.
   * @throws IllegalArgumentException
   *         if the key is invalid
   * @see #getUnifiedKey(String)
   */
  @NonNull
  @Nonempty
  public static String getUnifiedKeyOrThrow (@Nullable final String sKey)
  {
    final String ret = getUnifiedKey (sKey);
    if (ret == null)
      throw new IllegalArgumentException ("The configuration key '" +
                                          sKey +
                                          "' is invalid. After trimming and lower casing it must match " +
                                          KEY_REGEX +
                                          " and may not be longer than " +
                                          KEY_MAX_LENGTH +
                                          " characters");
    return ret;
  }

  /**
   * Log a warning if the provided configuration key is not valid according to
   * {@link #isValidKey(String)}. The warning is logged only once per key, so that the log is not
   * flooded. Keys that are only valid after trimming and lower casing are reported as well, because
   * lookups will be trimmed and case insensitive in the next major version.
   *
   * @param sKey
   *        The key to check. May be <code>null</code>. <code>null</code> and empty keys are ignored.
   * @param sOrigin
   *        A description where the key comes from, to be used in the warning (e.g. a file name). May
   *        not be <code>null</code>.
   * @return <code>true</code> if a warning was logged by this call, <code>false</code> if the key is
   *         valid, empty or if a warning for this key was already logged before.
   */
  @ChangeNextMajorRelease ("Reject invalid configuration keys")
  public static boolean warnOnceOnInvalidKey (@Nullable final String sKey, @NonNull final String sOrigin)
  {
    ValueEnforcer.notNull (sOrigin, "Origin");
    if (sKey == null || sKey.isEmpty () || isValidKey (sKey))
      return false;

    if (RW_LOCK.readLockedBoolean ( () -> WARNED_KEYS.contains (sKey)))
      return false;
    if (!RW_LOCK.writeLockedBoolean ( () -> WARNED_KEYS.add (sKey)))
    {
      // Another thread was quicker
      return false;
    }

    final String sUnifiedKey = getUnifiedKey (sKey);
    if (sUnifiedKey != null)
      LOGGER.warn ("The configuration key '" +
                   sKey +
                   "' (" +
                   sOrigin +
                   ") is not in its unified form '" +
                   sUnifiedKey +
                   "'. In the next major version configuration keys will be trimmed and lower cased.");
    else
      LOGGER.warn ("The configuration key '" +
                   sKey +
                   "' (" +
                   sOrigin +
                   ") is invalid. After trimming and lower casing it must match " +
                   KEY_REGEX +
                   " and may not be longer than " +
                   KEY_MAX_LENGTH +
                   " characters. In the next major version invalid configuration keys will be rejected.");
    return true;
  }
}
