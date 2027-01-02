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
package com.helger.security.keystore;

import java.security.Provider;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.concurrent.SimpleLock;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * The default implementation of {@link IKeyStoreDescriptor}.
 *
 * @author Philip Helger
 * @since 11.1.10
 */
@NotThreadSafe ("Hands out the mutable password array")
public class KeyStoreDescriptor implements IKeyStoreDescriptor
{
  final IKeyStoreType m_aType;
  final String m_sPath;
  final char [] m_aPassword;
  final Provider m_aProvider;
  private final SimpleLock m_aLock = new SimpleLock ();
  // Lazily initialised
  @GuardedBy ("m_aLock")
  private LoadedKeyStore m_aLKS;

  /**
   * Constructor.
   *
   * @param aType
   *        The key store type. May not be <code>null</code>.
   * @param sPath
   *        The path to the key store. May neither be <code>null</code> nor empty.
   * @param aPassword
   *        The password to access the key store. May not be <code>null</code>.
   * @param aProvider
   *        The security provider to use. May be <code>null</code>.
   * @deprecated Use {@link #builder()} instead
   */
  @Deprecated (forRemoval = true, since = "12.9.5")
  public KeyStoreDescriptor (@NonNull final IKeyStoreType aType,
                             @NonNull @Nonempty final String sPath,
                             final char @NonNull [] aPassword,
                             @Nullable final Provider aProvider)
  {
    ValueEnforcer.notNull (aType, "Type");
    ValueEnforcer.notEmpty (sPath, "Path");
    ValueEnforcer.notNull (aPassword, "Password");
    m_aType = aType;
    m_sPath = sPath;
    m_aPassword = aPassword;
    m_aProvider = aProvider;
  }

  /**
   * Constructor for the builder only.
   *
   * @param aBuilder
   *        The builder to take the data from. May not be <code>null</code>.
   * @since 12.9.5
   */
  protected KeyStoreDescriptor (@NonNull final KeyStoreDescriptorBuilder aBuilder)
  {
    this (aBuilder.m_aType,
          aBuilder.m_sPath,
          aBuilder.m_aPassword,
          aBuilder.m_aProvider);
  }

  /** {@inheritDoc} */
  @NonNull
  public final IKeyStoreType getKeyStoreType ()
  {
    return m_aType;
  }

  /** {@inheritDoc} */
  @NonNull
  @Nonempty
  public final String getKeyStorePath ()
  {
    return m_sPath;
  }

  /** {@inheritDoc} */
  @ReturnsMutableObject
  public final char @NonNull [] getKeyStorePassword ()
  {
    return m_aPassword;
  }

  /** {@inheritDoc} */
  @Nullable
  public final Provider getProvider ()
  {
    return m_aProvider;
  }

  /** {@inheritDoc} */
  @NonNull
  public LoadedKeyStore loadKeyStore ()
  {
    return m_aLock.lockedGet (() -> {
      if (m_aLKS == null)
        m_aLKS = KeyStoreHelper.loadKeyStore (m_aType, m_sPath, m_aPassword, m_aProvider);
      return m_aLKS;
    });
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Type", m_aType)
                                       .append ("Path", m_sPath)
                                       .appendPassword ("Password")
                                       .appendIfNotNull ("Provider", m_aProvider)
                                       .getToString ();
  }

  /**
   * @return A new builder for {@link KeyStoreDescriptor} objects. Never <code>null</code>.
   */
  @NonNull
  public static KeyStoreDescriptorBuilder builder ()
  {
    return new KeyStoreDescriptorBuilder ();
  }

  /**
   * Create a new builder using the provided descriptor.
   *
   * @param a
   *        The existing descriptor. May not be <code>null</code>.
   * @return A new builder for {@link KeyStoreDescriptor} objects. Never <code>null</code>.
   */
  @NonNull
  public static KeyStoreDescriptorBuilder builder (@NonNull final KeyStoreDescriptor a)
  {
    return new KeyStoreDescriptorBuilder (a);
  }
}
