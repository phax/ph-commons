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
package com.helger.jaxb;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.misc.Singleton;
import com.helger.base.log.ConditionalLogger;
import com.helger.base.log.IHasConditionalLogger;
import com.helger.base.log.ILogHandler;
import com.helger.cache.impl.ProviderCache;
import com.helger.cache.impl.ProviderCacheBuilder;

import jakarta.xml.bind.JAXBContext;

/**
 * Specific cache class for JAXB context elements. This is helpful, as the JAXB context creation is
 * a very time consuming task.
 *
 * @author Philip Helger
 */
@ThreadSafe
@Singleton
public final class JAXBContextCache extends ProviderCache <JAXBContextCacheKey, JAXBContext> implements
                                    IHasConditionalLogger
{
  @Immutable
  private static final class SingletonHolder
  {
    static final JAXBContextCache INSTANCE = new JAXBContextCache ();
  }

  private static final Logger LOGGER = LoggerFactory.getLogger (JAXBContextCache.class);
  private static final ConditionalLogger CONDLOG = new ConditionalLogger (LOGGER);

  private static volatile boolean s_bDefaultInstantiated = false;

  /**
   * @return <code>true</code> if logging is disabled, <code>false</code> if it is enabled.
   * @since 9.4.0
   */
  public static boolean isSilentMode ()
  {
    return CONDLOG.isDisabled ();
  }

  /**
   * Enable or disable certain regular log messages.
   *
   * @param bSilentMode
   *        <code>true</code> to disable logging, <code>false</code> to enable logging
   * @return The previous value of the silent mode.
   * @since 9.4.0
   */
  public static boolean setSilentMode (final boolean bSilentMode)
  {
    return !CONDLOG.setEnabled (!bSilentMode);
  }

  private JAXBContextCache ()
  {
    super (new ProviderCacheBuilder <JAXBContextCacheKey, JAXBContext> ().name (JAXBContextCache.class.getName ())
                                                                         .maxSize (1_000)
                                                                         .valueProvider (aCacheKey -> aCacheKey.createJAXBContext ((ILogHandler) CONDLOG)));
  }

  /**
   * @return <code>true</code> if the singleton has already been instantiated, <code>false</code>
   *         otherwise.
   */
  public static boolean isInstantiated ()
  {
    return s_bDefaultInstantiated;
  }

  /**
   * @return The singleton instance of this class. Never <code>null</code>.
   */
  @NonNull
  public static JAXBContextCache getInstance ()
  {
    final JAXBContextCache ret = SingletonHolder.INSTANCE;
    s_bDefaultInstantiated = true;
    return ret;
  }
}
