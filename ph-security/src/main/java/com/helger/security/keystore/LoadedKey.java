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

import java.security.KeyStore;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.array.ArrayHelper;
import com.helger.base.state.ISuccessIndicator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.text.util.TextHelper;

/**
 * This class contains the result of loading the configured private key as configured in the
 * configuration file.
 *
 * @author Philip Helger
 * @param <T>
 *        The key store entry type loaded.
 */
@Immutable
public class LoadedKey <T extends KeyStore.Entry> implements ISuccessIndicator
{
  private final T m_aKeyEntry;
  private final EKeyStoreLoadError m_eError;
  private final String [] m_aErrorParams;

  /**
   * Constructor.
   *
   * @param aKeyEntry
   *        The loaded key entry. May be <code>null</code> in case of error.
   * @param eError
   *        The error code. May be <code>null</code> in case of success.
   * @param aErrorParams
   *        The error parameters for formatting the error text. May be <code>null</code>.
   */
  public LoadedKey (@Nullable final T aKeyEntry,
                    @Nullable final EKeyStoreLoadError eError,
                    @Nullable final String... aErrorParams)
  {
    m_aKeyEntry = aKeyEntry;
    m_eError = eError;
    m_aErrorParams = ArrayHelper.getCopy (aErrorParams);
  }

  /**
   * @return <code>true</code> if the key was loaded successfully, <code>false</code> if an error
   *         occurred.
   */
  public boolean isSuccess ()
  {
    return m_aKeyEntry != null;
  }

  /**
   * @return The loaded key entry. Never <code>null</code> in case of success. Always
   *         <code>null</code> in case of failure.
   */
  @Nullable
  public T getKeyEntry ()
  {
    return m_aKeyEntry;
  }

  /**
   * @return The error code. Never <code>null</code> in case of failure. Always <code>null</code> in
   *         case of success.
   */
  @Nullable
  public EKeyStoreLoadError getError ()
  {
    return m_eError;
  }

  /**
   * @return The error parameters. Never <code>null</code> in case of failure. Always
   *         <code>null</code> in case of success.
   */
  @Nullable
  @ReturnsMutableCopy
  public String [] getErrorParams ()
  {
    return m_eError == null ? null : ArrayHelper.getCopy (m_aErrorParams);
  }

  /**
   * Get the error text
   *
   * @param aContentLocale
   *        The locale to use. May not be <code>null</code>.
   * @return <code>null</code> if no error occurred, the error text otherwise.
   */
  @Nullable
  public String getErrorText (@NonNull final Locale aContentLocale)
  {
    return m_eError == null ? null : m_eError.getDisplayTextWithArgs (aContentLocale, (Object []) m_aErrorParams);
  }

  /**
   * Get the error text from the provided {@link LoadedKey} in English.
   *
   * @param aLK
   *        The loaded key to get the error from. May be <code>null</code>.
   * @return <code>null</code> if no error occurred or if the parameter is <code>null</code>.
   */
  @Nullable
  public static String getLoadError (@Nullable final LoadedKey <?> aLK)
  {
    // Cannot be Locale.ROOT
    return aLK == null ? null : aLK.getErrorText (TextHelper.EN);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("KeyEntry", m_aKeyEntry)
                                       .append ("Error", m_eError)
                                       .append ("ErrorParams", m_aErrorParams)
                                       .getToString ();
  }
}
