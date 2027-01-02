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
package com.helger.base.thirdparty;

import java.util.LinkedHashSet;
import java.util.Set;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.ELockType;
import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.MustBeLocked;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.misc.Singleton;
import com.helger.annotation.style.CodingStyleguideUnaware;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.concurrent.SimpleReadWriteLock;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.spi.ServiceLoaderHelper;
import com.helger.base.state.EChange;

/**
 * This class manages all registered third party modules
 *
 * @author Philip Helger
 */
@ThreadSafe
@Singleton
public final class ThirdPartyModuleRegistry
{
  @Immutable
  private static final class SingletonHolder
  {
    private static final ThirdPartyModuleRegistry INSTANCE = new ThirdPartyModuleRegistry ();
  }

  private static final Logger LOGGER = LoggerFactory.getLogger (ThirdPartyModuleRegistry.class);
  private static volatile boolean s_bDefaultInstantiated = false;

  private final SimpleReadWriteLock m_aRWLock = new SimpleReadWriteLock ();
  @GuardedBy ("m_aRWLock")
  @CodingStyleguideUnaware
  private final Set <IThirdPartyModule> m_aModules = new LinkedHashSet <> ();

  private ThirdPartyModuleRegistry ()
  {
    reinitialize ();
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
   * @return The singleton instance of this registry. Never <code>null</code>.
   */
  @NonNull
  public static ThirdPartyModuleRegistry getInstance ()
  {
    final ThirdPartyModuleRegistry ret = SingletonHolder.INSTANCE;
    s_bDefaultInstantiated = true;
    return ret;
  }

  @NonNull
  @MustBeLocked (ELockType.WRITE)
  private EChange _registerThirdPartyModule (@NonNull final IThirdPartyModule aModule)
  {
    ValueEnforcer.notNull (aModule, "Module");

    return EChange.valueOf (m_aModules.add (aModule));
  }

  /**
   * Register a new third party module.
   *
   * @param aModule
   *        The module to register. May not be <code>null</code>.
   * @return {@link EChange#CHANGED} if the module was successfully registered,
   *         {@link EChange#UNCHANGED} if it was already registered.
   */
  @NonNull
  public EChange registerThirdPartyModule (@NonNull final IThirdPartyModule aModule)
  {
    return m_aRWLock.writeLockedGet (() -> _registerThirdPartyModule (aModule));
  }

  /**
   * @return A mutable copy of all registered third party modules. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public Set <IThirdPartyModule> getAllRegisteredThirdPartyModules ()
  {
    return m_aRWLock.readLockedGet (() -> new LinkedHashSet <> (m_aModules));
  }

  /**
   * @return The number of registered third party modules. Always &ge; 0.
   */
  @Nonnegative
  public int getRegisteredThirdPartyModuleCount ()
  {
    return m_aRWLock.readLockedInt (m_aModules::size);
  }

  /**
   * Reinitialise this registry by clearing all modules and reloading from SPI.
   */
  public void reinitialize ()
  {
    m_aRWLock.writeLocked (() -> {
      m_aModules.clear ();

      // Load all SPI implementations
      for (final IThirdPartyModuleProviderSPI aTPM : ServiceLoaderHelper.getAllSPIImplementations (IThirdPartyModuleProviderSPI.class))
      {
        final IThirdPartyModule [] aModules = aTPM.getAllThirdPartyModules ();
        if (aModules != null)
          for (final IThirdPartyModule aModule : aModules)
            _registerThirdPartyModule (aModule);
      }
    });

    if (LOGGER.isDebugEnabled ())
      LOGGER.debug ("Reinitialised " + ThirdPartyModuleRegistry.class.getName ());
  }
}
