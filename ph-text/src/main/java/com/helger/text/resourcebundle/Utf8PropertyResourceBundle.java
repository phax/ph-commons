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
package com.helger.text.resourcebundle;

import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.base.charset.CharsetHelper;
import com.helger.base.enforce.ValueEnforcer;

/**
 * Special property resource bundle that wraps all strings into UTF-8 strings.
 *
 * @author Philip Helger
 */
@ThreadSafe
final class Utf8PropertyResourceBundle extends ResourceBundle
{
  private final PropertyResourceBundle m_aBundle;

  Utf8PropertyResourceBundle (@NonNull final PropertyResourceBundle aBundle)
  {
    m_aBundle = ValueEnforcer.notNull (aBundle, "Bundle");
  }

  /**
   * @return The wrapped {@link PropertyResourceBundle}. Never <code>null</code>.
   */
  @NonNull
  public PropertyResourceBundle getBundle ()
  {
    return m_aBundle;
  }

  @Override
  public Enumeration <String> getKeys ()
  {
    return m_aBundle.getKeys ();
  }

  @Override
  protected Object handleGetObject (final String sKey)
  {
    final String sValue = m_aBundle.getString (sKey);
    // This does the main trick of converting the String to UTF-8
    return CharsetHelper.getAsStringInOtherCharset (sValue, StandardCharsets.ISO_8859_1, StandardCharsets.UTF_8);
  }
}
