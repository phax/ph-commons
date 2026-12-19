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
package com.helger.text;

import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;

/**
 * An abstract implementation of the {@link IHasText} that has default implementations for the
 * formatting things.
 *
 * @author Philip Helger
 */
@Immutable
public abstract class AbstractHasText implements IHasText
{
  protected AbstractHasText ()
  {}

  /**
   * Determine the locale to use.
   *
   * @param aContentLocale
   *        Requested locale. Never <code>null</code>.
   * @return The locale to use. May be <code>null</code>.
   */
  @Nullable
  protected Locale internalGetLocaleToUseWithFallback (@NonNull final Locale aContentLocale)
  {
    // No fallback handling vy default
    return aContentLocale;
  }

  /**
   * Main text resolving. Get the text in the passed locale.
   *
   * @param aContentLocale
   *        Locale to use. This is the locale resolved internally. Never <code>null</code>.
   * @return <code>null</code> if no such text present in the passed locale
   */
  @Nullable
  protected abstract String internalGetText (@NonNull Locale aContentLocale);

  /**
   * Get the text in the specified locale, applying locale fallback resolution.
   *
   * @param aContentLocale
   *        The locale to get the text for. May not be <code>null</code>.
   * @return The text in the resolved locale, or <code>null</code> if no matching text was found.
   */
  @Nullable
  public final String getText (@NonNull final Locale aContentLocale)
  {
    ValueEnforcer.notNull (aContentLocale, "ContentLocale");

    final Locale aLocaleToUse = internalGetLocaleToUseWithFallback (aContentLocale);
    return aLocaleToUse == null ? null : internalGetText (aLocaleToUse);
  }
}
