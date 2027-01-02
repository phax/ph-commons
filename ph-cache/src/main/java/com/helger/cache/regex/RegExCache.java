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
package com.helger.cache.regex;

import java.util.regex.Pattern;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.RegEx;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.misc.Singleton;
import com.helger.cache.impl.ProviderCache;
import com.helger.cache.impl.ProviderCacheBuilder;

/**
 * This class provides a cached for compiled regular expressions. It caches up to a limited number
 * of compiled {@link Pattern} objects.
 *
 * @author Philip Helger
 */
@ThreadSafe
@Singleton
public final class RegExCache extends ProviderCache <RegExPattern, Pattern>
{
  @Immutable
  private static final class SingletonHolder
  {
    private static final RegExCache INSTANCE = new RegExCache ();
  }

  /** The default number of items to keep in the cache */
  public static final int MAX_CACHE_SIZE = 1000;

  private static volatile boolean s_bDefaultInstantiated = false;

  private RegExCache ()
  {
    super (new ProviderCacheBuilder <RegExPattern, Pattern> ().name (RegExCache.class.getName ())
                                                              .maxSize (MAX_CACHE_SIZE)
                                                              .valueProvider (RegExPattern::getAsPattern));
  }

  /**
   * @return <code>true</code> if the singleton instance has been instantiated, <code>false</code>
   *         if not.
   */
  public static boolean isInstantiated ()
  {
    return s_bDefaultInstantiated;
  }

  /**
   * @return The singleton instance of this class. Never <code>null</code>.
   */
  @NonNull
  public static RegExCache getInstance ()
  {
    final RegExCache ret = SingletonHolder.INSTANCE;
    s_bDefaultInstantiated = true;
    return ret;
  }

  /**
   * Get the cached regular expression pattern.
   *
   * @param sRegEx
   *        The regular expression to retrieve. May neither be <code>null</code> nor empty.
   * @return The compiled regular expression pattern and never <code>null</code> .
   * @throws IllegalArgumentException
   *         If the passed regular expression has an illegal syntax
   */
  @NonNull
  public static Pattern getPattern (@NonNull @Nonempty @RegEx final String sRegEx)
  {
    return getInstance ().getFromCache (new RegExPattern (sRegEx));
  }

  /**
   * Get the cached regular expression pattern.
   *
   * @param sRegEx
   *        The regular expression to retrieve. May neither be <code>null</code> nor empty.
   * @param nOptions
   *        The options used for Pattern.compile
   * @return The compiled regular expression pattern and never <code>null</code> .
   * @see Pattern#compile(String, int)
   * @throws IllegalArgumentException
   *         If the passed regular expression has an illegal syntax
   */
  @NonNull
  public static Pattern getPattern (@NonNull @Nonempty @RegEx final String sRegEx, @Nonnegative final int nOptions)
  {
    return getInstance ().getFromCache (new RegExPattern (sRegEx, nOptions));
  }
}
